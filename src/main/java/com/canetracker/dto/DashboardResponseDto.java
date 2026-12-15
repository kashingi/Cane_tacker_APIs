package com.canetracker.dto;

import lombok.Data;

import java.util.List;

//Add your annotations here
@Data
public class DashboardResponseDto {
    private DashboardSummaryDto summary;
    private List<LocationPerformanceDto> performanceByLocation;
    private List<ExpenseResponseDto> recentExpenses;
    private List<RevenueResponseDto> recentRevenues;
}
