package com.example.employeemanagement.dto;

import java.math.BigDecimal;

public record EmployeeSummaryResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Double salary
) {}