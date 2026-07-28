package com.payroll.payrollsystem.controller;

import com.payroll.payrollsystem.dto.GeneratePayrollRequest;
import com.payroll.payrollsystem.dto.PayrollResponse;
import com.payroll.payrollsystem.service.PayrollService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll & Payslip", description = "Generate payroll and fetch payslips")
public class PayrollController {

    private final PayrollService payrollService;

    @PostMapping("/generate")
    public ResponseEntity<PayrollResponse> generate(@Valid @RequestBody GeneratePayrollRequest request) {
        return ResponseEntity.ok(payrollService.generatePayroll(request));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getByEmployee(employeeId));
    }

    // Acts as the payslip endpoint - one payroll record IS the payslip.
    @GetMapping("/{id}/payslip")
    public ResponseEntity<PayrollResponse> getPayslip(@PathVariable Long id) {
        return ResponseEntity.ok(payrollService.getPayslip(id));
    }

    @GetMapping("/report")
    public ResponseEntity<List<PayrollResponse>> getMonthlyReport(@RequestParam Integer month,
                                                                    @RequestParam Integer year) {
        return ResponseEntity.ok(payrollService.getByMonthAndYear(month, year));
    }
}
