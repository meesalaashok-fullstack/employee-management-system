
package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.DepartmentRequest;
import com.example.employeemanagement.dto.DepartmentResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.exception.DepartmentAlreadyExistsException;
import com.example.employeemanagement.exception.DepartmentInUseException;
import com.example.employeemanagement.exception.DepartmentNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import com.example.employeemanagement.dto.DepartmentWithEmployeesResponse;
import com.example.employeemanagement.dto.EmployeeSummaryResponse;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public DepartmentResponse createDepartment(DepartmentRequest request) {

        if (departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new DepartmentAlreadyExistsException(
                    "Department already exists " + request.name()
            );
        }

        Department department = new Department(
                request.name(),
                request.description()
        );

        Department savedDepartment = departmentRepository.save(department);

        return new DepartmentResponse(
                savedDepartment.getId(),
                savedDepartment.getName(),
                savedDepartment.getDescription()
        );
    }

    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(department -> new DepartmentResponse(
                        department.getId(),
                        department.getName(),
                        department.getDescription()
                ))
                .toList();
    }

    public DepartmentResponse updateDepartment(
            Long id, DepartmentRequest request) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(
                request.name(), id)) {
            throw new DepartmentAlreadyExistsException(
                    "Department already exists: " + request.name());
        }

        department.setName(request.name());
        department.setDescription(request.description());

        Department updatedDepartment = departmentRepository.save(department);

        return new DepartmentResponse(
                updatedDepartment.getId(),
                updatedDepartment.getName(),
                updatedDepartment.getDescription()
        );
    }

    public void deleteDepartment(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));
        
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new DepartmentInUseException(
                    "Cannot delete department because employees are assigned to it"
            );
        }

        departmentRepository.delete(department);
    }

    public DepartmentResponse getDepartmentById(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription()
        );
    }

    @Transactional(readOnly = true)
    public DepartmentWithEmployeesResponse getDepartmentWithEmployees(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id: " + id));

        List<EmployeeSummaryResponse> employees = department.getEmployees()
                .stream()
                .map(employee -> new EmployeeSummaryResponse(
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName(),
                        employee.getEmail(),
                        employee.getSalary()
                ))
                .toList();

        return new DepartmentWithEmployeesResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                employees
        );
    }
}
