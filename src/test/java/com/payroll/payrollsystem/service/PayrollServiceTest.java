package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.GeneratePayrollRequest;
import com.payroll.payrollsystem.dto.PayrollResponse;
import com.payroll.payrollsystem.entity.AttendanceStatus;
import com.payroll.payrollsystem.entity.Department;
import com.payroll.payrollsystem.entity.Employee;
import com.payroll.payrollsystem.entity.Payroll;
import com.payroll.payrollsystem.repository.AttendanceRepository;
import com.payroll.payrollsystem.repository.PayrollRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

// Tests only the calculation logic in PayrollService, using mocks for the repositories
// so we don't need a real database to run this test.
@ExtendWith(MockitoExtension.class)
class PayrollServiceTest {

    @Mock
    private PayrollRepository payrollRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private PayrollService payrollService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        Department department = Department.builder().id(1L).name("Engineering").build();

        employee = Employee.builder()
                .id(1L)
                .fullName("Rahul Sharma")
                .email("rahul@test.com")
                .baseSalary(31000.0) // easy number: 1000 per day for a 31-day month
                .department(department)
                .build();
    }

    @Test
    void shouldDeductSalaryForAbsentDays() {
        GeneratePayrollRequest request = new GeneratePayrollRequest();
        request.setEmployeeId(1L);
        request.setMonth(1); // January has 31 days
        request.setYear(2025);
        request.setAllowances(0.0);

        YearMonth yearMonth = YearMonth.of(2025, 1);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        when(payrollRepository.findByEmployeeIdAndMonthAndYear(1L, 1, 2025))
                .thenReturn(Optional.empty());
        when(employeeService.findEmployeeOrThrow(1L)).thenReturn(employee);
        when(attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                eq(1L), eq(start), eq(end), eq(AttendanceStatus.PRESENT))).thenReturn(29L);
        when(attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                eq(1L), eq(start), eq(end), eq(AttendanceStatus.ABSENT))).thenReturn(2L);

        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> {
            Payroll p = invocation.getArgument(0);
            p.setId(100L);
            p.setGeneratedOn(LocalDate.now());
            return p;
        });

        PayrollResponse response = payrollService.generatePayroll(request);

        // 31000 / 31 days = 1000 per day. 2 absent days = 2000 deducted.
        assertEquals(2000.0, response.getDeductions());
        assertEquals(29000.0, response.getNetSalary());
        assertEquals(2, response.getAbsentDays());
    }

    @Test
    void shouldAddAllowancesToNetSalary() {
        GeneratePayrollRequest request = new GeneratePayrollRequest();
        request.setEmployeeId(1L);
        request.setMonth(1);
        request.setYear(2025);
        request.setAllowances(1500.0);

        YearMonth yearMonth = YearMonth.of(2025, 1);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        when(payrollRepository.findByEmployeeIdAndMonthAndYear(1L, 1, 2025))
                .thenReturn(Optional.empty());
        when(employeeService.findEmployeeOrThrow(1L)).thenReturn(employee);
        when(attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                eq(1L), eq(start), eq(end), eq(AttendanceStatus.PRESENT))).thenReturn(31L);
        when(attendanceRepository.countByEmployeeIdAndAttendanceDateBetweenAndStatus(
                eq(1L), eq(start), eq(end), eq(AttendanceStatus.ABSENT))).thenReturn(0L);

        when(payrollRepository.save(any(Payroll.class))).thenAnswer(invocation -> {
            Payroll p = invocation.getArgument(0);
            p.setId(101L);
            p.setGeneratedOn(LocalDate.now());
            return p;
        });

        PayrollResponse response = payrollService.generatePayroll(request);

        // No absences, full basic salary + allowances.
        assertEquals(32500.0, response.getNetSalary());
    }
}
