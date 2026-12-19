package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

//Add your annotations here
@Data
public class FieldOperationRequestDto {

    private Long plantationId;

    private Long cuttingCycleId;

    private String operationType;

    private String description;

    private LocalDate operationDate;

    private BigDecimal cost;
}
