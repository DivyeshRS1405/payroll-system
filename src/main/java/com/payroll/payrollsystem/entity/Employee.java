package com.payroll.payrollsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    private String designation;

    @Column(nullable = false)
    private Double baseSalary;

    private LocalDate dateOfJoining;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    // Links this employee record to their login account.
    // Kept optional so admin can add employees before they get login access.
    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;
}
