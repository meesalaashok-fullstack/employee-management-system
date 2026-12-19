package com.example.employeemanagement.dto;

import java.util.List;

public record DepartmentWithEmployeesResponse(
        Long id,
        String name,
        String description,
        List<EmployeeSummaryResponse> employees
) {}