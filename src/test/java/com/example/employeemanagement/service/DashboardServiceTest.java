package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.DashboardSummaryResponse;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.DepartmentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.example.employeemanagement.dto.DepartmentEmployeeCountResponse;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void shouldReturnDashboardSummary() {

        when(employeeRepository.count()).thenReturn(15L);

        when(employeeRepository.countByEmploymentStatus("ACTIVE"))
                .thenReturn(10L);

        when(employeeRepository.countByEmploymentStatus("INACTIVE"))
                .thenReturn(3L);

        when(employeeRepository.countByEmploymentStatus("ON_LEAVE"))
                .thenReturn(2L);

        when(departmentRepository.count()).thenReturn(5L);

        DashboardSummaryResponse response =
                dashboardService.getDashboardSummary();

        assertEquals(15, response.totalEmployees());
        assertEquals(10, response.activeEmployees());
        assertEquals(3, response.inactiveEmployees());
        assertEquals(2, response.onLeaveEmployees());
        assertEquals(5, response.totalDepartments());

        verify(employeeRepository).count();
        verify(employeeRepository).countByEmploymentStatus("ACTIVE");
        verify(employeeRepository).countByEmploymentStatus("INACTIVE");
        verify(employeeRepository).countByEmploymentStatus("ON_LEAVE");
        verify(departmentRepository).count();
    }

    @Test
    void shouldReturnDepartmentEmployeeCounts() {

        List<DepartmentEmployeeCountResponse> departmentCounts =
                List.of(
                        new DepartmentEmployeeCountResponse(
                                6L, "Engineering", 3L
                        ),
                        new DepartmentEmployeeCountResponse(
                                2L, "HR", 2L
                        )
                );

        Mockito.when(employeeRepository.getDepartmentEmployeeCounts())
                .thenReturn(departmentCounts);

        List<DepartmentEmployeeCountResponse> response =
                dashboardService.getDepartmentEmployeeCounts();

        assertEquals(2, response.size());

        assertEquals("Engineering", response.get(0).departmentName());
        assertEquals(3L, response.get(0).employeeCount());

        assertEquals("HR", response.get(1).departmentName());
        assertEquals(2L, response.get(1).employeeCount());

        Mockito.verify(employeeRepository)
                .getDepartmentEmployeeCounts();
    }
}