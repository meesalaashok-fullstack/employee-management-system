package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployeeIdAndYear(
            Long employeeId,
            Integer year
    );

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndYear(
            Long employeeId,
            String leaveType,
            Integer year
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       SELECT lb FROM LeaveBalance lb
       WHERE lb.employee.id = :employeeId
       AND lb.leaveType = :leaveType
       AND lb.year = :year
       """)
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeAndYearWithLock(
            @Param("employeeId") Long employeeId,
            @Param("leaveType") String leaveType,
            @Param("year") Integer year
    );
}