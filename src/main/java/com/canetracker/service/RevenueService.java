package com.canetracker.service;

import com.canetracker.dto.RevenueRequestDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface RevenueService {
    ResponseEntity<?> createRevenue(RevenueRequestDto revenueDto);

    ResponseEntity<?> getRevenuesByPlantation(Long plantationId);

    ResponseEntity<?> getMyRevenues();

    ResponseEntity<?> getRevenueById(Long id);

    ResponseEntity<?> updateRevenue(Long id, RevenueRequestDto revenueDto);

    ResponseEntity<?> deleteRevenue(Long id);
}
