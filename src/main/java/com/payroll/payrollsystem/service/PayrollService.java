package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.GeneratePayrollRequest;
import com.payroll.payrollsystem.dto.PayrollResponse;
import com.payroll.payrollsystem.entity.AttendanceStatus;
import com.payroll.payrollsystem.entity.Employee;
import com.payroll.payrollsystem.entity.Payroll;
import com.payroll.payrollsystem.exception.DuplicateResourceException;
import com.payroll.payrollsystem.exception.ResourceNotFoundException;
import com.payroll.payrollsystem.repository.AttendanceRepository;
import com.payroll.payrollsystem.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    // Simple, fresher-level salary formula:
    // 1. Find how many working days were in the month.
    // 2. Find how many days the employee was actually present.
    // 3. Per-day salary = basicSalary / totalDaysInMonth.
    // 4. Deduct per-day salary for every absent day.
    // 5. Net salary = basic - deductions + allowances.
    public PayrollResponse generatePayroll(GeneratePayrollRequest request) {

        payrollRepository.findByEmployeeIdAndMonthAndYear(
                        request.getEmployeeId(), request.getMonth(), request.getYear())
                .ifPresent(p -> {
                    throw new DuplicateResourceException(
                            "Payroll already generated for this employee for " + request.getMonth() + "/" + request.getYear());
                });

        Employee employee = employeeService.findEmployeeOrThrow(request.getEmployeeId());

        YearMonth yearMonth = YearMonth.of(request.getYear(), request.getMonth());
        LocalDate startOfMonth = yearMonth.atDay(1);
        LocalDate endOfMonth = yearMonth.atEndOfMonth();
        int totalDaysInMonth = yearMonth.lengthOfMonth();

        long presentDays = attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                employee.getId(), startOfMonth, endOfMonth, AttendanceStatus.PRESENT);

        long absentDays = attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                employee.getId(), startOfMonth, endOfMonth, AttendanceStatus.ABSENT);

        double perDaySalary = employee.getBaseSalary() / totalDaysInMonth;
        double deductions = perDaySalary * absentDays;
        double allowances = request.getAllowances() != null ? request.getAllowances() : 0.0;

        double netSalary = employee.getBaseSalary() - deductions + allowances;

        Payroll payroll = Payroll.builder()
                .employee(employee)
                .month(request.getMonth())
                .year(request.getYear())
                .basicSalary(employee.getBaseSalary())
                .allowances(allowances)
                .deductions(deductions)
                .netSalary(netSalary)
                .presentDays((int) presentDays)
                .absentDays((int) absentDays)
                .build();

        Payroll saved = payrollRepository.save(payroll);
        return mapToResponse(saved);
    }

    public List<PayrollResponse> getByEmployee(Long employeeId) {
        return payrollRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PayrollResponse getPayslip(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found with id: " + payrollId));
        return mapToResponse(payroll);
    }

    public List<PayrollResponse> getByMonthAndYear(Integer month, Integer year) {
        return payrollRepository.findByMonthAndYear(month, year)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PayrollResponse mapToResponse(Payroll payroll) {
        return new PayrollResponse(
                payroll.getId(),
                payroll.getEmployee().getId(),
                payroll.getEmployee().getFullName(),
                payroll.getMonth(),
                payroll.getYear(),
                payroll.getBasicSalary(),
                payroll.getAllowances(),
                payroll.getDeductions(),
                payroll.getNetSalary(),
                payroll.getPresentDays(),
                payroll.getAbsentDays(),
                payroll.getGeneratedOn()
        );
    }
}
