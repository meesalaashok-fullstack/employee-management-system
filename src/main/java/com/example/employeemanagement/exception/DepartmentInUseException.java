package com.example.employeemanagement.exception;

public class DepartmentInUseException extends RuntimeException {

    public DepartmentInUseException(String message) {
        super(message);
    }
}