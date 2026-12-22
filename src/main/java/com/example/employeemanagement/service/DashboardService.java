package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.DashboardSummaryResponse;
import com.example.employeemanagement.dto.DepartmentEmployeeCountResponse;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.DepartmentRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public DashboardService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public DashboardSummaryResponse getDashboardSummary() {

        long totalEmployees = employeeRepository.count();

        long activeEmployees =
                employeeRepository.countByEmploymentStatus("ACTIVE");

        long inactiveEmployees =
                employeeRepository.countByEmploymentStatus("INACTIVE");

        long onLeaveEmployees =
                employeeRepository.countByEmploymentStatus("ON_LEAVE");

        long totalDepartments = departmentRepository.count();

        return new DashboardSummaryResponse(
                totalEmployees,
                activeEmployees,
                inactiveEmployees,
                onLeaveEmployees,
                totalDepartments
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<DepartmentEmployeeCountResponse> getDepartmentEmployeeCounts() {

        return employeeRepository.getDepartmentEmployeeCounts();
    }
}