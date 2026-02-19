package com.myapp.service;

import com.myapp.entity.Department;
import com.myapp.entity.Employee;
import com.myapp.enumeration.Role;
import com.myapp.repository.DepartmentRepository;
import com.myapp.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;


    @Transactional
    public String createEmployee(String name, String email, String departmentId, String password, String role) {

        Employee employee = new Employee();
        String empId = generateEmpId();

        employee.setEmployeeId(empId);
        employee.setName(name);
        employee.setEmail(email);
        employee.setPassword(password);

        try {
            employee.setRole(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException e) {
            employee.setRole(Role.EMPLOYEE);
        }


        if (departmentId != null && !departmentId.isEmpty()) {
            Department department = departmentRepository.findByDepartmentId(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found: " + departmentId));
            employee.setDepartment(department);
        }

        employeeRepository.save(employee);
        return empId;
    }


    @Transactional
    public void assignManagerToEmployee(String targetEmpId, String managerEmpId) {
        Employee targetEmployee = employeeRepository.findByEmployeeId(targetEmpId)
                .orElseThrow(() -> new IllegalArgumentException("Target employee not found: " + targetEmpId));

        Employee manager = employeeRepository.findByEmployeeId(managerEmpId)
                .orElseThrow(() -> new IllegalArgumentException("Manager not found: " + managerEmpId));

        targetEmployee.setManager(manager);
        employeeRepository.save(targetEmployee);
    }


    public String generateEmpId() {

        return "EMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}