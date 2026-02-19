package com.myapp.entity;


import com.myapp.enumeration.Role;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeId;
    private String name;
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.EMPLOYEE;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    private String password;

    @OneToMany(mappedBy = "assignedTo")
    private List<Asset> assignedAssets;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<AssetRequest> assetRequests;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<Expense> expenses;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private List<SupportTicket> supportTickets;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;


}