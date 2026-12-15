package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

//Add your annotations here
@Data
public class PlantationRequestDto {

    private String locationName;

    private BigDecimal totalAcres;

    private LocalDate leasingStartDate;

    private String status;

    private Long ownerId;
}
