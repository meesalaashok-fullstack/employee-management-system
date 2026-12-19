package com.example.employeemanagement.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {
}