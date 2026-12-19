package com.example.employeemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DocumentUploadRequest(

        @NotBlank(message = "Document type is required")
        @Pattern(
                regexp = "RESUME|ID_PROOF|OFFER_LETTER",
                message = "Invalid document type"
        )
        String documentType

) {}