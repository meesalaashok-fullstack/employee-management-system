package com.example.employeemanagement.dto;

public record LeaveBalanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String leaveType,
        Integer year,
        Integer totalDays,
        Integer usedDays,
        Integer availableDays
) {}