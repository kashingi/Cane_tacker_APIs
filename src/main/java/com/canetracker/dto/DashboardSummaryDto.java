package com.canetracker.dto;

import lombok.Data;

import java.math.BigDecimal;

//Add your annotations here
@Data
public class DashboardSummaryDto {

    private BigDecimal totalExpenses;
    private BigDecimal totalRevenue;
    private BigDecimal totalSales;          // same as totalRevenue for now
    private BigDecimal netProfit;
}
