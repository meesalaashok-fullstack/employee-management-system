package com.example.employeemanagement.repository;

import com.example.employeemanagement.dto.DepartmentEmployeeCountResponse;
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
    WHERE (
        :name IS NULL OR
        LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR
        LOWER(e.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
    )
    AND (
        :department IS NULL OR
        LOWER(e.department.name) = LOWER(:department)
    )
    AND (:minSalary IS NULL OR e.salary >= :minSalary)
    AND (:maxSalary IS NULL OR e.salary <= :maxSalary)
    """)
    Page<Employee> searchAndFilterEmployees(
            @Param("name") String name,
            @Param("department") String department,
            @Param("minSalary") Double minSalary,
            @Param("maxSalary") Double maxSalary,
            Pageable pageable
    );


    boolean existsByDepartmentId(Long departmentId);

    long countByEmploymentStatus(String employmentStatus);

    @Query("""
    SELECT new com.example.employeemanagement.dto.DepartmentEmployeeCountResponse(
        e.department.id,
        e.department.name,
        COUNT(e)
    )
    FROM Employee e
    GROUP BY e.department.id, e.department.name
    ORDER BY e.department.name
    """)
    List<DepartmentEmployeeCountResponse> getDepartmentEmployeeCounts();
}
