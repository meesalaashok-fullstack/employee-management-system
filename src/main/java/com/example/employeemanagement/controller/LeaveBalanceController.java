package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.LeaveBalanceResponse;
import com.example.employeemanagement.dto.LeaveBalanceUpdateRequest;
import com.example.employeemanagement.service.LeaveBalanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-balances")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    public LeaveBalanceController(
            LeaveBalanceService leaveBalanceService) {
        this.leaveBalanceService = leaveBalanceService;
    }

    // Admin assigns annual entitlement
    @PostMapping
    public ResponseEntity<LeaveBalanceResponse> assignLeaveBalance(
            @Valid @RequestBody LeaveBalanceUpdateRequest request) {

        return ResponseEntity.ok(
                leaveBalanceService.assignLeaveBalance(request));
    }

    // Get employee's yearly leave balances
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveBalanceResponse>> getEmployeeBalances(
            @PathVariable Long employeeId,
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                leaveBalanceService.getEmployeeLeaveBalances(
                        employeeId, year));
    }

    // Get specific leave type balance
    @GetMapping("/employee/{employeeId}/type/{leaveType}")
    public ResponseEntity<LeaveBalanceResponse> getLeaveBalance(
            @PathVariable Long employeeId,
            @PathVariable String leaveType,
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                leaveBalanceService.getLeaveBalance(
                        employeeId, leaveType, year));
    }
}