package com.myapp.repository;

import com.myapp.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department,Long> {
    Department findByName(String departmentName);

    Optional<Department> findByDepartmentId(String deptId);
}
