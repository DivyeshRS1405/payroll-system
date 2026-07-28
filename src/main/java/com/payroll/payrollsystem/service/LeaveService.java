package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.LeaveRequestDto;
import com.payroll.payrollsystem.dto.LeaveResponseDto;
import com.payroll.payrollsystem.entity.Employee;
import com.payroll.payrollsystem.entity.LeaveRequest;
import com.payroll.payrollsystem.entity.LeaveStatus;
import com.payroll.payrollsystem.exception.ResourceNotFoundException;
import com.payroll.payrollsystem.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;

    public LeaveResponseDto applyLeave(LeaveRequestDto request) {
        Employee employee = employeeService.findEmployeeOrThrow(request.getEmployeeId());

        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new RuntimeException("To date cannot be before from date");
        }

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(employee)
                .leaveType(request.getLeaveType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        return mapToResponse(saved);
    }

    public List<LeaveResponseDto> getByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<LeaveResponseDto> getAll() {
        return leaveRequestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public LeaveResponseDto approve(Long id) {
        return updateStatus(id, LeaveStatus.APPROVED);
    }

    public LeaveResponseDto reject(Long id) {
        return updateStatus(id, LeaveStatus.REJECTED);
    }

    private LeaveResponseDto updateStatus(Long id, LeaveStatus status) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + id));

        leaveRequest.setStatus(status);
        LeaveRequest updated = leaveRequestRepository.save(leaveRequest);
        return mapToResponse(updated);
    }

    private LeaveResponseDto mapToResponse(LeaveRequest leaveRequest) {
        return new LeaveResponseDto(
                leaveRequest.getId(),
                leaveRequest.getEmployee().getId(),
                leaveRequest.getEmployee().getFullName(),
                leaveRequest.getLeaveType(),
                leaveRequest.getFromDate(),
                leaveRequest.getToDate(),
                leaveRequest.getReason(),
                leaveRequest.getStatus()
        );
    }
}
