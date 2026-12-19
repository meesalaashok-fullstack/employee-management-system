package com.example.employeemanagement.dto;

public record AuthRequest(
        String username,
        String password
) {
}