package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.AttendanceRequest;
import com.payroll.payrollsystem.dto.AttendanceResponse;
import com.payroll.payrollsystem.entity.Attendance;
import com.payroll.payrollsystem.entity.Employee;
import com.payroll.payrollsystem.exception.DuplicateResourceException;
import com.payroll.payrollsystem.exception.ResourceNotFoundException;
import com.payroll.payrollsystem.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceResponse markAttendance(AttendanceRequest request) {
        Employee employee = employeeService.findEmployeeOrThrow(request.getEmployeeId());

        // Prevent marking attendance twice for the same employee on the same day.
        attendanceRepository.findByEmployeeIdAndAttendanceDate(request.getEmployeeId(), request.getAttendanceDate())
                .ifPresent(a -> {
                    throw new DuplicateResourceException(
                            "Attendance already marked for this employee on " + request.getAttendanceDate());
                });

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .attendanceDate(request.getAttendanceDate())
                .status(request.getStatus())
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    public List<AttendanceResponse> getByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AttendanceResponse updateStatus(Long id, AttendanceRequest request) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with id: " + id));

        attendance.setStatus(request.getStatus());
        Attendance updated = attendanceRepository.save(attendance);
        return mapToResponse(updated);
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getEmployee().getFullName(),
                attendance.getAttendanceDate(),
                attendance.getStatus()
        );
    }
}
