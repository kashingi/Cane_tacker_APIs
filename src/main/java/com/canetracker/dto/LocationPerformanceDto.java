package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;

//Add your annotations here
@Data
public class LocationPerformanceDto {
    private Long plantationId;
    private String locationName;
    private BigDecimal acres;
    private BigDecimal sales;
    private BigDecimal expenses;
    private BigDecimal revenue;
    private BigDecimal netProfit;
}
