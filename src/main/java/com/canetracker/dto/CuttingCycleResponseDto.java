package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

//Add your annotations here
@Data
public class CuttingCycleResponseDto {

    private Long id;
    private String cycleType;
    private Integer cycleNumber;
    private LocalDate harvestDate;
    private BigDecimal quantityHarvestedTons;
    private String notes;
    private Instant createdAt;
}
