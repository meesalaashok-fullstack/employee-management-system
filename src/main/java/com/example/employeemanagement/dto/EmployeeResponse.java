
package com.example.employeemanagement.dto;

import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Long departmentId,
        String departmentName,
        Double salary,
        LocalDate joiningDate,
        String address,
        String phoneNumber,
        LocalDate dateOfBirth,
        String gender,
        String profilePhoto,
        String emergencyContact,
        String designation,
        String employmentStatus
) {
}
