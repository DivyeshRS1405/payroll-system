package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.DashboardResponse;
import com.payroll.payrollsystem.entity.AttendanceStatus;
import com.payroll.payrollsystem.entity.LeaveStatus;
import com.payroll.payrollsystem.repository.AttendanceRepository;
import com.payroll.payrollsystem.repository.DepartmentRepository;
import com.payroll.payrollsystem.repository.EmployeeRepository;
import com.payroll.payrollsystem.repository.LeaveRequestRepository;
import com.payroll.payrollsystem.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

// Pulls together small pieces of data from other repositories into one summary object.
// This keeps the controller from having to call five different services separately.
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final AttendanceRepository attendanceRepository;
    private final PayrollRepository payrollRepository;

    public DashboardResponse getSummary() {
        LocalDate today = LocalDate.now();

        long totalEmployees = employeeRepository.count();
        long totalDepartments = departmentRepository.count();

        long pendingLeaves = leaveRequestRepository.findAll().stream()
                .filter(l -> l.getStatus() == LeaveStatus.PENDING)
                .count();

        long presentToday = attendanceRepository.findAll().stream()
                .filter(a -> a.getAttendanceDate().equals(today) && a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        long absentToday = attendanceRepository.findAll().stream()
                .filter(a -> a.getAttendanceDate().equals(today) && a.getStatus() == AttendanceStatus.ABSENT)
                .count();

        double totalPayrollThisMonth = payrollRepository
                .findByMonthAndYear(today.getMonthValue(), today.getYear())
                .stream()
                .mapToDouble(p -> p.getNetSalary())
                .sum();

        return new DashboardResponse(
                totalEmployees, totalDepartments, pendingLeaves, presentToday, absentToday, totalPayrollThisMonth);
    }
}
