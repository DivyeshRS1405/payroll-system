package com.payroll.payrollsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private Double baseSalary;
    private LocalDate dateOfJoining;
    private String departmentName;
}
