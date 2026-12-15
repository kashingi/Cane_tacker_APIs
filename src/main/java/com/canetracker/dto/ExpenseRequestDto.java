package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

//Add your annotations here
@Data
public class ExpenseRequestDto {

    private Long plantationId;

    private Long cuttingCycleId;

    private String category;

    private String description;

    private LocalDate transactionDate;

    private BigDecimal amount;
}
