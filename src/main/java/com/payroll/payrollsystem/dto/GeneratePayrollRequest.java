package com.payroll.payrollsystem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GeneratePayrollRequest {

    @NotNull(message = "Employee id is required")
    private Long employeeId;

    @NotNull(message = "Month is required")
    @Min(1)
    @Max(12)
    private Integer month;

    @NotNull(message = "Year is required")
    private Integer year;

    // Optional extra allowance amount (e.g. bonus). Defaults to 0 if not sent.
    private Double allowances = 0.0;
}
