package com.payroll.payrollsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardResponse {
    private long totalEmployees;
    private long totalDepartments;
    private long pendingLeaveRequests;
    private long presentToday;
    private long absentToday;
    private double totalPayrollThisMonth;
}
