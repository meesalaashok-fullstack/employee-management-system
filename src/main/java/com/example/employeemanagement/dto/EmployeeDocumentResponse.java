package com.example.employeemanagement.dto;

import java.time.LocalDateTime;

public record EmployeeDocumentResponse(
        Long id,
        Long employeeId,
        String fileName,
        String documentType,
        String contentType,
        Long fileSize,
        LocalDateTime uploadedAt
) {}