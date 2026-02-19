package com.myapp.repository;

import com.myapp.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByEmployeeId(Long employeeId);

    List<Expense> findByStatus(Expense.ExpenseStatus status);

    Optional<Expense> getByExpenseId(String expenseId);

    Optional<Expense> findByExpenseId(String expenseId);

    List<Expense> findTop5ByEmployee_EmployeeIdOrderByExpenseDateDesc(String employeeId);
}