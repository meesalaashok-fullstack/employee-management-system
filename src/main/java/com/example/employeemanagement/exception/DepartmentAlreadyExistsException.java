
package com.example.employeemanagement.exception;

public class DepartmentAlreadyExistsException
        extends RuntimeException {

    public DepartmentAlreadyExistsException(String message) {
        super(message);
    }
}
