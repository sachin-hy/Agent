package com.myapp.service;

import com.myapp.entity.Employee;
import com.myapp.entity.Expense;
import com.myapp.repository.EmployeeRepository;
import com.myapp.repository.ExpenseRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final EmployeeRepository employeeRepository;
    private final ExpenseRepository expenseRepository;

    @Transactional
    public String saveExpense(String employeeId, String vendor, Double amount,
                              String description, String receiptDocumentUrl) {

        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));

        Expense expense = new Expense();
        String expId = generateExpenseId();

        expense.setEmployee(employee);
        expense.setExpenseId(expId);
        expense.setVendor(vendor);
        expense.setAmount(amount);
        expense.setExpenseDate(LocalDate.now());
        expense.setDescription(description);
        expense.setReceiptDocumentUrl(receiptDocumentUrl);
        expense.setStatus(Expense.ExpenseStatus.SUBMITTED);

        expenseRepository.save(expense);

         return expId;
    }


    @Transactional(readOnly = true)
    public Expense.ExpenseStatus getExpenseStatus(String expenseId) {
        Expense expense = expenseRepository.findByExpenseId(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found with ID: " + expenseId));

        return expense.getStatus();
    }


    @Transactional(readOnly = true)
    public List<Expense> getRecentExpenses(String employeeId) {

        return expenseRepository.findTop5ByEmployee_EmployeeIdOrderByExpenseDateDesc(employeeId);
    }


    @Transactional
    public void updateExpenseStatus(String expenseId, Expense.ExpenseStatus newStatus) {

        Expense expense = expenseRepository.findByExpenseId(expenseId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found with ID: " + expenseId));

        expense.setStatus(newStatus);
        expenseRepository.save(expense);
    }


    private String generateExpenseId() {
        return "EXP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}