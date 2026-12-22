package com.example.employeemanagement.dto;

public record DashboardSummaryResponse(
        long totalEmployees,
        long activeEmployees,
        long inactiveEmployees,
        long onLeaveEmployees,
        long totalDepartments
) {
}