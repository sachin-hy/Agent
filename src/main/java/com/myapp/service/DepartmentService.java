package com.myapp.service;

import com.myapp.entity.Department;
import com.myapp.entity.Employee;
import com.myapp.repository.DepartmentRepository;
import com.myapp.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;


    @Transactional
    public String createDepartment(String name, String managerEmpId) {

        Department department = new Department();
        String deptId = generateId();

        department.setDepartmentId(deptId);
        department.setName(name);


        if (managerEmpId != null && !managerEmpId.isEmpty()) {
            Employee manager = employeeRepository.findByEmployeeId(managerEmpId)
                    .orElseThrow(() -> new IllegalArgumentException("Manager not found with ID: " + managerEmpId));
            department.setManager(manager);
        }

        departmentRepository.save(department);
        return deptId;
    }





    @Transactional
    public void addDepartmentManager(String deptId, String managerEmpId) {

        Employee manager = employeeRepository.findByEmployeeId(managerEmpId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + managerEmpId));

        Department department = departmentRepository.findByDepartmentId(deptId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + deptId));

        department.setManager(manager);
        departmentRepository.save(department);
    }



    @Transactional
    public void addEmployeeToDepartment(String empId, String deptId) {
        Employee employee = employeeRepository.findByEmployeeId(empId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + empId));

        Department department = departmentRepository.findByDepartmentId(deptId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + deptId));

        employee.setDepartment(department);
        employeeRepository.save(employee);
    }




    public String generateId() {
        return "DEPT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}