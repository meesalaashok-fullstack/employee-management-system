package com.example.employeemanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public record LeaveBalanceUpdateRequest(

        @NotNull(message = "Employee ID is required")
        @Positive(message = "Employee ID must be positive")
        Long employeeId,

        @NotNull(message = "Leave type is required")
        @Pattern(
                regexp = "CASUAL|SICK|EARNED",
                message = "Leave type must be CASUAL, SICK, or EARNED"
        )
        String leaveType,

        @NotNull(message = "Year is required")
        @Min(2020)
        @Max(2100)
        Integer year,

        @NotNull(message = "Total leave days are required")
        @Min(0)
        @Max(365)
        Integer totalDays
) {}