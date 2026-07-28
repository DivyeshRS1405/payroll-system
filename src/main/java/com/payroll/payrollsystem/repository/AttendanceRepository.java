package com.payroll.payrollsystem.repository;

import com.payroll.payrollsystem.entity.Attendance;
import com.payroll.payrollsystem.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeId(Long employeeId);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(Long employeeId, LocalDate start, LocalDate end);

    long countByEmployeeIdAndAttendanceDateBetweenAndStatus(
            Long employeeId, LocalDate start, LocalDate end, AttendanceStatus status);
}
