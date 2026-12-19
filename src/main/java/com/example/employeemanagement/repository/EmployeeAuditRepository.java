package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.EmployeeAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeAuditRepository
        extends JpaRepository<EmployeeAudit, Long> {
}