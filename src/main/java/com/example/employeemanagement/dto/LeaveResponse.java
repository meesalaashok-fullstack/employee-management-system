package com.example.employeemanagement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaveResponse(

        Long id,
        Long employeeId,
        String employeeName,
        String leaveType,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        String status,
        String adminComment,
        LocalDateTime appliedAt,
        LocalDateTime reviewedAt

) {}