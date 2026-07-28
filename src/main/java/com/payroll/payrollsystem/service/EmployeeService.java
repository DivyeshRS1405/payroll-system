package com.payroll.payrollsystem.service;

import com.payroll.payrollsystem.dto.EmployeeRequest;
import com.payroll.payrollsystem.dto.EmployeeResponse;
import com.payroll.payrollsystem.entity.Department;
import com.payroll.payrollsystem.entity.Employee;
import com.payroll.payrollsystem.exception.DuplicateResourceException;
import com.payroll.payrollsystem.exception.ResourceNotFoundException;
import com.payroll.payrollsystem.repository.DepartmentRepository;
import com.payroll.payrollsystem.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee already exists with email: " + request.getEmail());
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + request.getDepartmentId()));

        Employee employee = Employee.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .designation(request.getDesignation())
                .baseSalary(request.getBaseSalary())
                .dateOfJoining(request.getDateOfJoining())
                .department(department)
                .build();

        Employee saved = employeeRepository.save(employee);
        return mapToResponse(saved);
    }

    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public EmployeeResponse getById(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        return mapToResponse(employee);
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = findEmployeeOrThrow(id);

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + request.getDepartmentId()));

        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDesignation(request.getDesignation());
        employee.setBaseSalary(request.getBaseSalary());
        employee.setDateOfJoining(request.getDateOfJoining());
        employee.setDepartment(department);

        Employee updated = employeeRepository.save(employee);
        return mapToResponse(updated);
    }

    public void delete(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
    }

    // Used by the payroll and attendance services to work with the raw entity, not just the DTO.
    public Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private EmployeeResponse mapToResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDesignation(),
                employee.getBaseSalary(),
                employee.getDateOfJoining(),
                employee.getDepartment() != null ? employee.getDepartment().getName() : null
        );
    }
}
