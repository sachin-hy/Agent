package com.myapp.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "assets")
@Data
@NoArgsConstructor
@Getter
@Setter
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String assetType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id")
    private Employee assignedTo;

    @Enumerated(EnumType.STRING)
    private AssetStatus status= AssetStatus.AVAILABLE;;

    private LocalDate purchaseDate;
    private Double cost;

    public enum AssetStatus {
        AVAILABLE, IN_USE, MAINTENANCE, RETIRED
    }
}