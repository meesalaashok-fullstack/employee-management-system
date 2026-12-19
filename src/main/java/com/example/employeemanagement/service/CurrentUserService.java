
package com.example.employeemanagement.service;

import com.example.employeemanagement.entity.AppUser;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.AppUserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final AppUserRepository appUserRepository;

    public CurrentUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser getCurrentUser() {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application user not found: " + username));
    }

    public Employee getCurrentEmployee() {

        AppUser user = getCurrentUser();

        if (user.getEmployee() == null) {
            throw new ResourceNotFoundException(
                    "No employee profile linked to this user");
        }

        return user.getEmployee();
    }

    public Long getCurrentEmployeeId() {
        return getCurrentEmployee().getId();
    }
}
