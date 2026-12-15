package com.canetracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

//Add your annotations here
@Data
@Entity
@Table(name = "revenues")
public class Revenue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plantation_id", nullable = false)
    private Plantation plantation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cutting_cycle_id")
    private CuttingCycle cuttingCycle;

    @Column(nullable = false, length = 150)
    private String buyerName;

    @Column(precision = 12, scale = 2)
    private BigDecimal quantityTons;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;                  // total amount received in KES

    @Column(nullable = false)
    private LocalDate transactionDate;

    @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
