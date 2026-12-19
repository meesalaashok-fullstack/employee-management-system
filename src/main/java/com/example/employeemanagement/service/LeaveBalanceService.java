package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.LeaveBalanceResponse;
import com.example.employeemanagement.dto.LeaveBalanceUpdateRequest;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.LeaveBalance;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.LeaveBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;

    public LeaveBalanceService(
            LeaveBalanceRepository leaveBalanceRepository,
            EmployeeRepository employeeRepository, CurrentUserService currentUserService) {
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
    }

    // Admin assigns or updates annual leave entitlement
    @Transactional
    public LeaveBalanceResponse assignLeaveBalance(
            LeaveBalanceUpdateRequest request) {

        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.employeeId()));

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeAndYear(
                        request.employeeId(),
                        request.leaveType(),
                        request.year())
                .orElseGet(() -> new LeaveBalance(
                        employee,
                        request.leaveType(),
                        request.year(),
                        request.totalDays(),
                        0
                ));

        // Don't reduce entitlement below already-used days
        if (request.totalDays() < balance.getUsedDays()) {
            throw new IllegalArgumentException(
                    "Total leave days cannot be less than already used days");
        }

        balance.setTotalDays(request.totalDays());

        return mapToResponse(leaveBalanceRepository.save(balance));
    }

    // Employee/Admin views annual balances
    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getEmployeeLeaveBalances(
            Long employeeId,
            Integer year) {

        validateEmployeeAccess(employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException(
                    "Employee not found with id: " + employeeId);
        }

        return leaveBalanceRepository
                .findByEmployeeIdAndYear(employeeId, year)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get a specific leave balance
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getLeaveBalance(
            Long employeeId,
            String leaveType,
            Integer year) {

        validateEmployeeAccess(employeeId);

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndLeaveTypeAndYear(
                        employeeId,
                        leaveType,
                        year)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave balance not found"));

        return mapToResponse(balance);
    }

    private LeaveBalanceResponse mapToResponse(LeaveBalance balance) {

        Employee employee = balance.getEmployee();

        return new LeaveBalanceResponse(
                balance.getId(),
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                balance.getLeaveType(),
                balance.getYear(),
                balance.getTotalDays(),
                balance.getUsedDays(),
                balance.getAvailableDays()
        );
    }

    private void validateEmployeeAccess(Long employeeId) {

        boolean isAdmin = org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            Long currentEmployeeId =
                    currentUserService.getCurrentEmployeeId();

            if (!currentEmployeeId.equals(employeeId)) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You are not allowed to access another employee's leave balance");
            }
        }
    }
}