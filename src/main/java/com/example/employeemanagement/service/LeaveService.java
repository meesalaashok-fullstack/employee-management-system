package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.LeaveRequestDto;
import com.example.employeemanagement.dto.LeaveResponse;
import com.example.employeemanagement.dto.LeaveReviewRequest;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.LeaveBalance;
import com.example.employeemanagement.entity.LeaveRequest;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.LeaveBalanceRepository;
import com.example.employeemanagement.repository.LeaveRequestRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final CurrentUserService currentUserService;
    private static final Logger log =
            LoggerFactory.getLogger(LeaveService.class);

    private final EmailService emailService;

    public LeaveService(
            LeaveRequestRepository leaveRepository,
            EmployeeRepository employeeRepository, LeaveBalanceRepository leaveBalanceRepository, CurrentUserService currentUserService, EmailService emailService) {
        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.currentUserService = currentUserService;
        this.emailService = emailService;
    }

    // Apply for leave
    @Transactional
    public LeaveResponse applyLeave(LeaveRequestDto request) {

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        Employee employee = currentUserService.getCurrentEmployee();

        boolean overlapping = leaveRepository
                .existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee.getId(),
                        List.of("PENDING", "APPROVED"),
                        request.endDate(),
                        request.startDate()
                );

        if (overlapping) {
            throw new IllegalArgumentException(
                    "Leave request overlaps with an existing pending or approved leave");
        }

        LeaveRequest leave = new LeaveRequest();

        leave.setEmployee(employee);
        leave.setLeaveType(request.leaveType());
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setReason(request.reason());
        leave.setStatus("PENDING");
        leave.setAppliedAt(LocalDateTime.now());

        // Save leave request
        LeaveRequest savedLeave = leaveRepository.save(leave);

        // Capture employee details
        String employeeEmail = employee.getEmail();
        String employeeName = employee.getFirstName()
                + " " + employee.getLastName();

        // Send email only after successful database commit
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {
                            emailService.sendLeaveAppliedEmail(
                                    employeeEmail,
                                    employeeName,
                                    savedLeave.getLeaveType(),
                                    savedLeave.getStartDate().toString(),
                                    savedLeave.getEndDate().toString()
                            );

                            log.info(
                                    "Leave application confirmation email sent to: {}",
                                    employeeEmail
                            );

                        } catch (Exception e) {

                            log.error(
                                    "Leave saved, but confirmation email failed for: {}",
                                    employeeEmail,
                                    e
                            );
                        }
                    }
                }
        );

        return mapToResponse(savedLeave);
    }

    // Get all leave requests
    @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaves() {

        return leaveRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get leave requests by employee
    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeavesByEmployee(Long employeeId) {

        boolean isAdmin = org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            Employee currentEmployee = currentUserService.getCurrentEmployee();

            if (!currentEmployee.getId().equals(employeeId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You are not allowed to access another employee's leave history");
            }
        }

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found with id: " + employeeId);
        }

        return leaveRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get leave request by ID
    @Transactional(readOnly = true)
    public LeaveResponse getLeaveById(Long leaveId) {

        LeaveRequest leave = getLeaveEntity(leaveId);

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            Long currentEmployeeId =
                    currentUserService.getCurrentEmployeeId();

            Long leaveEmployeeId = leave.getEmployee().getId();

            if (!currentEmployeeId.equals(leaveEmployeeId)) {
                throw new AccessDeniedException(
                        "You are not allowed to view this leave request");
            }
        }

        return mapToResponse(leave);
    }

    // Admin approves or rejects leave
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public LeaveResponse reviewLeave(
            Long leaveId,
            LeaveReviewRequest request) {

        LeaveRequest leave = leaveRepository
                .findByIdWithLock(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave request not found with id: " + leaveId));

        if (!"PENDING".equals(leave.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending leave requests can be reviewed");
        }

        if ("APPROVED".equals(request.status())) {

            int leaveDays = calculateLeaveDays(
                    leave.getStartDate(),
                    leave.getEndDate());

            int year = leave.getStartDate().getYear();

            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeIdAndLeaveTypeAndYearWithLock(
                            leave.getEmployee().getId(),
                            leave.getLeaveType(),
                            year)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Leave balance not configured for employee"));

            if (balance.getAvailableDays() < leaveDays) {
                throw new IllegalArgumentException(
                        "Insufficient leave balance");
            }

            balance.setUsedDays(
                    balance.getUsedDays() + leaveDays);

            leaveBalanceRepository.save(balance);
        }

        leave.setStatus(request.status());
        leave.setAdminComment(request.adminComment());
        leave.setReviewedAt(LocalDateTime.now());

        LeaveRequest savedLeave = leaveRepository.save(leave);

        // Capture employee and leave details
        String employeeEmail = savedLeave.getEmployee().getEmail();

        String employeeName =
                savedLeave.getEmployee().getFirstName()
                        + " " + savedLeave.getEmployee().getLastName();

        String leaveType = savedLeave.getLeaveType();
        String startDate = savedLeave.getStartDate().toString();
        String endDate = savedLeave.getEndDate().toString();
        String status = savedLeave.getStatus();
        String adminComment = savedLeave.getAdminComment();

        // Send notification after successful database commit
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            if ("APPROVED".equals(status)) {

                                emailService.sendLeaveApprovalEmail(
                                        employeeEmail,
                                        employeeName,
                                        startDate,
                                        endDate
                                );

                                log.info(
                                        "Leave approval email sent to: {}",
                                        employeeEmail
                                );

                            } else if ("REJECTED".equals(status)) {

                                emailService.sendLeaveRejectionEmail(
                                        employeeEmail,
                                        employeeName,
                                        startDate,
                                        endDate,
                                        adminComment
                                );

                                log.info(
                                        "Leave rejection email sent to: {}",
                                        employeeEmail
                                );
                            }

                        } catch (Exception e) {

                            log.error(
                                    "Leave reviewed, but notification email failed for: {}",
                                    employeeEmail,
                                    e
                            );
                        }
                    }
                }
        );

        return mapToResponse(savedLeave);
    }

    private LeaveRequest getLeaveEntity(Long leaveId) {

        return leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave request not found with id: " + leaveId));
    }

    private LeaveResponse mapToResponse(LeaveRequest leave) {

        Employee employee = leave.getEmployee();

        return new LeaveResponse(
                leave.getId(),
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                leave.getLeaveType(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getAdminComment(),
                leave.getAppliedAt(),
                leave.getReviewedAt()
        );
    }

    private int calculateLeaveDays(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate) {

        return (int) (
                java.time.temporal.ChronoUnit.DAYS.between(
                        startDate, endDate) + 1
        );
    }
}