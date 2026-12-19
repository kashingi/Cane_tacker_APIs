package com.canetracker.service;

import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface DashboardService {
    ResponseEntity<?> getDashboard(java.lang.Integer year, String period);
}
