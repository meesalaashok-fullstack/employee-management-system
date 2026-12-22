package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.ActivityLogResponse;
import com.example.employeemanagement.dto.DashboardSummaryResponse;
import com.example.employeemanagement.dto.DepartmentEmployeeCountResponse;
import com.example.employeemanagement.service.ActivityLogService;
import com.example.employeemanagement.service.DashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final ActivityLogService activityLogService;

    public DashboardController(DashboardService dashboardService, ActivityLogService activityLogService) {
        this.dashboardService = dashboardService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {

        return ResponseEntity.ok(
                dashboardService.getDashboardSummary()
        );
    }

    @GetMapping("/department-employee-counts")
    public ResponseEntity<List<DepartmentEmployeeCountResponse>>
    getDepartmentEmployeeCounts() {

        return ResponseEntity.ok(
                dashboardService.getDepartmentEmployeeCounts()
        );
    }

    @GetMapping("/recent-activities")
    public ResponseEntity<List<ActivityLogResponse>> getRecentActivities() {
        return ResponseEntity.ok(
                activityLogService.getRecentActivities()
        );
    }
}