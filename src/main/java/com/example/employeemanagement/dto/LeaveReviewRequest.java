package com.example.employeemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LeaveReviewRequest(

        @NotBlank(message = "Status is required")
        @Pattern(
                regexp = "APPROVED|REJECTED",
                message = "Status must be APPROVED or REJECTED"
        )
        String status,

        @Size(max = 500, message = "Admin comment cannot exceed 500 characters")
        String adminComment

) {}