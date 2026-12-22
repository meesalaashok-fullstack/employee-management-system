
package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeAudit;
import com.example.employeemanagement.exception.DepartmentNotFoundException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeAuditRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;

import java.util.List;

@Service
public class EmployeeService {

    private static final Logger log =
            LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final EmployeeAuditRepository auditRepository;
    private final DepartmentRepository departmentRepository;
    private final EmailService emailService;
    private final ActivityLogService activityLogService;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeAuditRepository auditRepository, DepartmentRepository departmentRepository, EmailService emailService, ActivityLogService activityLogService) {
        this.employeeRepository = employeeRepository;
        this.auditRepository = auditRepository;
        this.departmentRepository = departmentRepository;
        this.emailService = emailService;
        this.activityLogService = activityLogService;
    }

    // Create Employee
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public EmployeeResponse saveEmployee(EmployeeRequest request) {

        log.info("Creating employee with email: {}", request.email());
        Employee employee = new Employee();

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDepartment(getDepartmentById(request.departmentId()));
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setAddress(request.address());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setDateOfBirth(request.dateOfBirth());
        employee.setGender(request.gender());
        employee.setProfilePhoto(request.profilePhoto());
        employee.setEmergencyContact(request.emergencyContact());
        employee.setDesignation(request.designation());
        employee.setEmploymentStatus(request.employmentStatus());
        employee.setJoiningDate(request.joiningDate());

        Employee savedEmployee = employeeRepository.save(employee);

        activityLogService.logActivity(
                "EMPLOYEE_CREATED",
                "New employee created: " + savedEmployee.getFirstName()
                        + " " + savedEmployee.getLastName()
        );
        
        EmployeeAudit audit = new EmployeeAudit(
                "EMPLOYEE_CREATED",
                savedEmployee.getEmail()
        );

        auditRepository.save(audit);

        log.info("Employee and audit record saved successfully");

        // Send welcome email only after successful DB commit
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {
                            String employeeName =
                                    savedEmployee.getFirstName() + " "
                                            + savedEmployee.getLastName();

                            emailService.sendWelcomeEmail(
                                    savedEmployee.getEmail(),
                                    employeeName
                            );

                            log.info(
                                    "Welcome email sent to: {}",
                                    savedEmployee.getEmail()
                            );

                        } catch (Exception exception) {

                            log.error(
                                    "Employee created, but welcome email failed for: {}",
                                    savedEmployee.getEmail(),
                                    exception
                            );
                        }
                    }
                }
        );
        return mapToResponse(savedEmployee);
    }

    // Get Employee By ID
    @PreAuthorize("hasRole('ADMIN') or @currentUserService.getCurrentEmployeeId() == #p0")
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found: " + id));

        return mapToResponse(employee);
    }

    // Update Employee
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found: " + id));

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDepartment(getDepartmentById(request.departmentId()));
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());

        Employee updatedEmployee = employeeRepository.save(employee);

        activityLogService.logActivity(
                "EMPLOYEE_UPDATED",
                "Employee updated: " + employee.getFirstName()
                        + " " + employee.getLastName()
        );

        return mapToResponse(updatedEmployee);
    }

    // Delete Employee
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteEmployee(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found: " + id);
        }

        activityLogService.logActivity(
                "EMPLOYEE_DELETED",
                "Employee deleted with ID: " + id
        );

        employeeRepository.deleteById(id);
    }

    // Entity to Response DTO conversion
    private EmployeeResponse mapToResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                employee.getSalary(),
                employee.getJoiningDate(),
                employee.getAddress(),
                employee.getPhoneNumber(),
                employee.getDateOfBirth(),
                employee.getGender(),
                employee.getProfilePhoto(),
                employee.getEmergencyContact(),
                employee.getDesignation(),
                employee.getEmploymentStatus()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeResponse> searchEmployees(String name) {

        return employeeRepository
                .findByFirstNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @PreAuthorize("hasRole('ADMIN')")
    public Page<EmployeeResponse> searchAndFilterEmployees(
            String name,
            String department,
            Double minSalary,
            Double maxSalary,
            Pageable pageable) {

        return employeeRepository
                .searchAndFilterEmployees(
                        name,
                        department,
                        minSalary,
                        maxSalary,
                        pageable
                )
                .map(this::mapToResponse);
    }


    private Department getDepartmentById(Long departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + departmentId));
    }

}
