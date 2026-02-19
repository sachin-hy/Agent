package com.myapp.service;


import com.myapp.entity.Department;
import com.myapp.entity.DepartmentBudget;
import com.myapp.repository.DepartmentBudgetRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class DepartmentBudgetService {

    @Autowired
    DepartmentBudgetRepository departmentBudgetRepository;
    @Autowired
    DepartmentService departmentService;


    public record DepartmentBudgetRequest(Double monthlyLimit,Double yearlyLimit,String departmentName){};

    @Transactional
    public DepartmentBudget save(DepartmentBudgetRequest request)
    {
          Department department = departmentService.findByName(request.departmentName);

          DepartmentBudget departmentBudget = new DepartmentBudget();
          departmentBudget.setDepartment(department);
          departmentBudget.setMonthlyLimit(request.monthlyLimit);
          departmentBudget.setYearlyLimit(request.yearlyLimit);

          departmentBudgetRepository.save(departmentBudget);

          return departmentBudget;
    }
}
