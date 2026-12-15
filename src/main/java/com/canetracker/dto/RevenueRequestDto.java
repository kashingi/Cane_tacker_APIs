package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

//Add your annotations here
@Data
public class RevenueRequestDto {

    private Long plantationId;

    private Long cuttingCycleId;

    private String buyerName;

    private BigDecimal quantityTons;

    private BigDecimal amount;

    private LocalDate transactionDate;
}
