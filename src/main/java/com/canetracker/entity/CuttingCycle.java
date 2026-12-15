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
@Table(name = "cutting_cycles")
public class CuttingCycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plantation_id", nullable = false)
    private Plantation plantation;

    @Column(nullable = false, length = 50)
    private String cycleType;                 // FIRST_CUTTING, SECOND_CUTTING, THIRD_CUTTING, etc.

    @Column(nullable = false)
    private Integer cycleNumber;              // 1, 2, 3, 4...

    private LocalDate harvestDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal quantityHarvestedTons;

    @Column(length = 500)
    private String notes;
    private String status = "ACTIVE";   // ACTIVE or INACTIVE

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
