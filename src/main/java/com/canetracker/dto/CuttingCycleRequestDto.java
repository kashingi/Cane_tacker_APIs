package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

//Add your annotations here
@Data
public class CuttingCycleRequestDto {

    private String cycleType;                 // e.g. "FIRST_CUTTING"

    private LocalDate harvestDate;

    private BigDecimal quantityHarvestedTons;

    private String notes;
}
