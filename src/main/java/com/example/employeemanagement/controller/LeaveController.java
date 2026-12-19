package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.LeaveRequestDto;
import com.example.employeemanagement.dto.LeaveResponse;
import com.example.employeemanagement.dto.LeaveReviewRequest;
import com.example.employeemanagement.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Apply for leave
    @PostMapping
    public ResponseEntity<LeaveResponse> applyLeave(
            @Valid @RequestBody LeaveRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveService.applyLeave(request));
    }

    // Get all leave requests
    @GetMapping
    public ResponseEntity<List<LeaveResponse>> getAllLeaves() {

        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    // Get leaves by employee ID
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponse>> getLeavesByEmployee(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                leaveService.getLeavesByEmployee(employeeId));
    }

    // Get leave by ID
    @GetMapping("/{leaveId}")
    public ResponseEntity<LeaveResponse> getLeaveById(
            @PathVariable Long leaveId) {

        return ResponseEntity.ok(
                leaveService.getLeaveById(leaveId));
    }

    // Admin approves or rejects leave
    @PatchMapping("/{leaveId}/review")
    public ResponseEntity<LeaveResponse> reviewLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveReviewRequest request) {

        return ResponseEntity.ok(
                leaveService.reviewLeave(leaveId, request));
    }
}