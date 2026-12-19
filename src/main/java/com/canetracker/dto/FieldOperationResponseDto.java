package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

//Add your annotations here
@Data
public class FieldOperationResponseDto {
    private Long id;
    private Long plantationId;
    private String plantationName;
    private Long cuttingCycleId;
    private String cycleType;
    private String operationType;
    private String description;
    private LocalDate operationDate;
    private BigDecimal cost;
    private String status;
    private Instant createdAt;
}
