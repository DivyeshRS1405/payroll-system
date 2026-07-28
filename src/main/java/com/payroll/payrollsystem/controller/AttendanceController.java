package com.payroll.payrollsystem.controller;

import com.payroll.payrollsystem.dto.AttendanceRequest;
import com.payroll.payrollsystem.dto.AttendanceResponse;
import com.payroll.payrollsystem.service.AttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Mark and view employee attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<AttendanceResponse> markAttendance(@Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.ok(attendanceService.markAttendance(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AttendanceResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(attendanceService.getByEmployee(employeeId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttendanceResponse> updateStatus(@PathVariable Long id,
                                                             @Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.ok(attendanceService.updateStatus(id, request));
    }
}
