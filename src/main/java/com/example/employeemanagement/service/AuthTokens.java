package com.example.employeemanagement.service;

public record AuthTokens(
        String accessToken,
        String refreshToken
) {
}