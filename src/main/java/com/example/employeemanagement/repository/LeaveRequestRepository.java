package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.List;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    // Get all leave requests of an employee
    List<LeaveRequest> findByEmployeeId(Long employeeId);

    // Get requests based on status
    List<LeaveRequest> findByStatus(String status);

    // Get employee leave requests based on status
    List<LeaveRequest> findByEmployeeIdAndStatus(
            Long employeeId, String status);

    boolean existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId,
            List<String> statuses,
            java.time.LocalDate endDate,
            java.time.LocalDate startDate
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT lr FROM LeaveRequest lr
       WHERE lr.id = :leaveId
       """)
    Optional<LeaveRequest> findByIdWithLock(
            @Param("leaveId") Long leaveId
    );
}