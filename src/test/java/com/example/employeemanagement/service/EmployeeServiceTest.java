
package com.example.employeemanagement.service;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeAuditRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Mock
    private EmployeeAuditRepository auditRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmailService emailService;

    @Test
    void shouldSearchAndFilterEmployees() {

        Pageable pageable = Pageable.unpaged();

        Page<Employee> employeePage =
                new PageImpl<>(List.of());

        Mockito.when(employeeRepository.searchAndFilterEmployees(
                null, null, null, null, pageable
        )).thenReturn(employeePage);

        employeeService.searchAndFilterEmployees(
                null, null, null, null, pageable
        );

        Mockito.verify(employeeRepository).searchAndFilterEmployees(
                null, null, null, null, pageable
        );
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {

        Long employeeId = 999L;

        // Mock repository returns empty result
        org.mockito.Mockito.when(
                employeeRepository.findById(employeeId)
        ).thenReturn(java.util.Optional.empty());

        // Verify expected exception
        ResourceNotFoundException exception =
                org.junit.jupiter.api.Assertions.assertThrows(
                        ResourceNotFoundException.class,
                        () -> employeeService.getEmployeeById(employeeId)
                );

        // Verify exception message
        org.junit.jupiter.api.Assertions.assertEquals(
                "Employee not found: 999",
                exception.getMessage()
        );
    }


}
