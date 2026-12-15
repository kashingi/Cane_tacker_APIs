package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.DashboardResponseDto;
import com.canetracker.dto.DashboardSummaryDto;
import com.canetracker.dto.LocationPerformanceDto;
import com.canetracker.entity.Plantation;
import com.canetracker.entity.User;
import com.canetracker.repository.ExpenseRepository;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.RevenueRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.DashboardService;
import com.canetracker.utils.CaneTrackUtils;
import com.canetracker.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//Add your annotations here
@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PlantationRepository plantationRepository;
    private final ExpenseRepository expenseRepository;
    private final RevenueRepository revenueRepository;
    private final UserRepository userRepository;


    @Override
    public ResponseEntity<?> getDashboard(Integer year, String period) {
        try {
            List<Plantation> plantations;

            if (SecurityUtils.isAdmin()) {
                plantations = plantationRepository.findAll();
            } else if (SecurityUtils.isOwner()) {
                Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
                if (currentUser.isEmpty()) {
                    return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
                }
                plantations = plantationRepository.findByOwnerIdOrderByCreatedAtDesc(currentUser.get().getId());
            } else {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            BigDecimal totalExpenses = BigDecimal.ZERO;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            List<LocationPerformanceDto> performanceList = new ArrayList<>();

            for (Plantation p : plantations) {
                if (!"ACTIVE".equalsIgnoreCase(p.getStatus())) continue;

                // Calculate expenses for this plantation
                BigDecimal expenses = expenseRepository
                        .findByPlantationIdAndStatusOrderByTransactionDateDesc(p.getId(), "ACTIVE")
                        .stream()
                        .map(e -> e.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Calculate revenue for this plantation
                BigDecimal revenue = revenueRepository
                        .findByPlantationIdAndStatusOrderByTransactionDateDesc(p.getId(), "ACTIVE")
                        .stream()
                        .map(r -> r.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal netProfit = revenue.subtract(expenses);

                totalExpenses = totalExpenses.add(expenses);
                totalRevenue = totalRevenue.add(revenue);

                LocationPerformanceDto loc = new LocationPerformanceDto();
                loc.setPlantationId(p.getId());
                loc.setLocationName(p.getLocationName());
                loc.setAcres(p.getTotalAcres());
                loc.setSales(revenue);
                loc.setExpenses(expenses);
                loc.setRevenue(revenue);
                loc.setNetProfit(netProfit);

                performanceList.add(loc);
            }

            DashboardSummaryDto summary = new DashboardSummaryDto();
            summary.setTotalExpenses(totalExpenses);
            summary.setTotalRevenue(totalRevenue);
            summary.setTotalSales(totalRevenue);
            summary.setNetProfit(totalRevenue.subtract(totalExpenses));

            DashboardResponseDto response = new DashboardResponseDto();
            response.setSummary(summary);
            response.setPerformanceByLocation(performanceList);

            // You can add recent activities later
            response.setRecentExpenses(List.of());
            response.setRecentRevenues(List.of());

            return CaneTrackUtils.getResponseEntity("Dashboard data retrieved successfully", response, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
