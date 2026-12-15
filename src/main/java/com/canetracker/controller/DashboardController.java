package com.canetracker.controller;

import com.canetracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping(path = "/v1/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<?> getDashboard(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String period) {
        return dashboardService.getDashboard(year, period);
    }
}
