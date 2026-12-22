package com.example.employeemanagement.dto;

import java.time.LocalDateTime;

public record ActivityLogResponse(
        Long id,
        String activityType,
        String description,
        LocalDateTime activityTime
) {}