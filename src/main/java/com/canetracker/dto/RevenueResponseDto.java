package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

//Add your annotations here
@Data
public class RevenueResponseDto {
    private Long id;
    private Long plantationId;
    private String plantationName;
    private Long cuttingCycleId;
    private String cycleType;
    private String buyerName;
    private BigDecimal quantityTons;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private String status;
    private Instant createdAt;
}
