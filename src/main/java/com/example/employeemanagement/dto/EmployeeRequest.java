
package com.example.employeemanagement.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EmployeeRequest(

        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email")
        String email,

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Long departmentId,

        @NotNull(message = "Salary is required")
        @Positive(message = "Salary must be greater than zero")
        Double salary,

        @NotNull(message = "Joining date is required")
        @PastOrPresent(message = "Joining date cannot be in the future")
        LocalDate joiningDate,

        @Size(max = 1000, message = "Address cannot exceed 1000 characters")
        String address,

        @Pattern(regexp = "^$|^[0-9]{10,15}$",
                message = "Phone number must contain 10 to 15 digits")
        String phoneNumber,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        String gender,

        @Size(max = 500, message = "Profile photo path cannot exceed 500 characters")
        String profilePhoto,

        @Size(max = 100, message = "Emergency contact cannot exceed 100 characters")
        String emergencyContact,

        @Size(max = 100, message = "Designation cannot exceed 100 characters")
        String designation,

        @Pattern(regexp = "^$|^(ACTIVE|INACTIVE|ON_LEAVE)$",
                message = "Employment status must be ACTIVE, INACTIVE or ON_LEAVE")
        String employmentStatus
) {
}
