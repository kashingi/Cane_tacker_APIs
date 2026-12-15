package com.canetracker.service;

import com.canetracker.dto.CuttingCycleRequestDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface CuttingCycleService {

    ResponseEntity<?> addCuttingCycle(Long plantationId, CuttingCycleRequestDto cycleDto);

    ResponseEntity<?> getCuttingCycles(Long plantationId);

    ResponseEntity<?> updateCuttingCycle(Long plantationId, CuttingCycleRequestDto cycleRequestDto);

    ResponseEntity<?> deleteCuttingCycle(Long plantationId);
}
