package com.example.employeemanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_audit")
public class EmployeeAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;

    private String employeeEmail;

    private LocalDateTime createdAt;

    public EmployeeAudit() {
    }

    public EmployeeAudit(String action, String employeeEmail) {
        this.action = action;
        this.employeeEmail = employeeEmail;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}