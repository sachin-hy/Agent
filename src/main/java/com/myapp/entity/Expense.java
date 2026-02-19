package com.myapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Data
@NoArgsConstructor
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(unique = true, nullable = false)
    private String expenseId;


    private String vendor;
    private Double amount;
    private LocalDate expenseDate;
    private String description;

    private String receiptDocumentUrl;

    @Enumerated(EnumType.STRING)
    private ExpenseStatus status;

    public enum ExpenseStatus {
        SUBMITTED, PROCESSING, APPROVED, REJECTED
    }
}