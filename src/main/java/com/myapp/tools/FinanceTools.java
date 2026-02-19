package com.myapp.tools;

import com.myapp.entity.Expense;
import com.myapp.service.ExpenseService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;


@Configuration
public class FinanceTools {

    private ExpenseService expenseService;
    // ==========================================
    // 1. save the new expense in company
    // ==========================================
    public record LogExpenseRequest(String employeeId, String vendor, Double amount, String description, String receiptDocumentUrl) {}
    public record LogExpenseResponse(String expenseId, String status, String message) {}

    @Bean
    @Description("Logs a new business expense for reimbursement. Requires the employee ID, vendor name, exact amount, and a brief description of the business purpose.")
    public Function<LogExpenseRequest, LogExpenseResponse> logExpenseTool() {
        return request -> {


            String savedExpenseId= expenseService.saveExpense(
                    request.employeeId(),
                    request.vendor(),
                    request.amount(),
                    request.description(),
                    request.receiptDocumentUrl()
            );

            return new LogExpenseResponse(
                    savedExpenseId,
                    "submitted",
                    "Expense of  has been successfully submitted to accounting."
            );
        };
    }


    // ==========================================
    // check expense status
    // ==========================================
    public record ReimbursementStatusRequest(String employeeId, String expenseId) {}
    public record ReimbursementStatusResponse(String expenseId, String status, String updateMessage) {}

    @Bean
    @Description("Checks the current accounting status (SUBMITTED, PROCESSING, REIMBURSED) of a previously submitted expense using its Expense ID.")
    public Function<ReimbursementStatusRequest, ReimbursementStatusResponse> checkReimbursementStatusTool() {
        return request -> {
            Expense.ExpenseStatus status =
                    expenseService.getExpenseStatus(
                            request.expenseId()
                    );

            return new ReimbursementStatusResponse(
                    request.expenseId(),
                    status.name(),""
            );
        };
    }

    // ==========================================
    // get all expense and  there status of employee
    // ==========================================
    public record RecentExpensesRequest(String employeeId) {}
    public record ExpenseSummary(String expenseId, String vendor, Double amount, String status) {}
    public record RecentExpensesResponse(List<ExpenseSummary> expenses) {}

    @Bean
    @Description("Retrieves a list of the user's recently submitted expenses and their current statuses.")
    public Function<RecentExpensesRequest, RecentExpensesResponse> getRecentExpensesTool() {
        return request -> {
            List<Expense> expense =  expenseService.getRecentExpenses(request.employeeId());

            List<ExpenseSummary> summaries = expense.stream()
                    .map(exp -> new ExpenseSummary(
                            exp.getExpenseId(),
                            exp.getVendor(),
                            exp.getAmount(),
                            exp.getStatus().name()
                    ))
                    .toList();

            return new RecentExpensesResponse(summaries);
        };
    }
}
