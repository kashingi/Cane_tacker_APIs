package com.canetracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

//Add your annotations here
@Data
@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String username;                // email of the user who performed the action

    @Column(nullable = false, length = 50)
    private String action;                  // CREATE, UPDATE, DELETE, LOGIN, etc.

    @Column(nullable = false, length = 100)
    private String entityName;              // Plantation, Expense, Revenue, CuttingCycle...

    private Long entityId;

    @Column(length = 1000)
    private String details;                 // optional description / old → new values

    @Column(length = 50)
    private String ipAddress;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
