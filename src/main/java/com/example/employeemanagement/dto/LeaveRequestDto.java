package com.example.employeemanagement.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record LeaveRequestDto(

        @NotBlank(message = "Leave type is required")
        @Pattern(
                regexp = "CASUAL|SICK|EARNED",
                message = "Leave type must be CASUAL, SICK, or EARNED"
        )
        String leaveType,

        @NotNull(message = "Start date is required")
        @FutureOrPresent(message = "Start date cannot be in the past")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        @FutureOrPresent(message = "End date cannot be in the past")
        LocalDate endDate,

        @NotBlank(message = "Reason is required")
        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        String reason

) {}