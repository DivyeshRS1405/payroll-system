package com.payroll.payrollsystem.controller;

import com.payroll.payrollsystem.dto.LeaveRequestDto;
import com.payroll.payrollsystem.dto.LeaveResponseDto;
import com.payroll.payrollsystem.service.LeaveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@Tag(name = "Leave Management", description = "Apply for leave and manage approvals")
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<LeaveResponseDto> applyLeave(@Valid @RequestBody LeaveRequestDto request) {
        return ResponseEntity.ok(leaveService.applyLeave(request));
    }

    @GetMapping
    public ResponseEntity<List<LeaveResponseDto>> getAll() {
        return ResponseEntity.ok(leaveService.getAll());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponseDto>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(leaveService.getByEmployee(employeeId));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<LeaveResponseDto> approve(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.approve(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<LeaveResponseDto> reject(@PathVariable Long id) {
        return ResponseEntity.ok(leaveService.reject(id));
    }
}
