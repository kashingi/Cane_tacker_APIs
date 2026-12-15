package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

//Add your annotations here
@Data
public class PlantationResponseDto {

    private Long id;
    private String locationName;
    private BigDecimal totalAcres;
    private LocalDate leasingStartDate;
    private String status;
    private List<CuttingCycleResponseDto> cuttingCycles;
    private Instant createdAt;
    private Instant updatedAt;
}
