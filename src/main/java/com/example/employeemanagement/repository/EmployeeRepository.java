package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.Employee;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByFirstNameContainingIgnoreCase(String firstName);

    @Query("""
    SELECT e FROM Employee e
    WHERE (:department IS NULL OR
           LOWER(e.department.name) = LOWER(:department))
    AND (:minSalary IS NULL OR e.salary >= :minSalary)
    AND (:maxSalary IS NULL OR e.salary <= :maxSalary)
    """)
    Page<Employee> filterEmployees(
            @Param("department") String department,
            @Param("minSalary") Double minSalary,
            @Param("maxSalary") Double maxSalary,
            Pageable pageable
    );

    boolean existsByDepartmentId(Long departmentId);
}
