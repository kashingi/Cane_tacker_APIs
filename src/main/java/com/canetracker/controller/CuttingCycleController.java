package com.canetracker.controller;

import com.canetracker.dto.CuttingCycleRequestDto;
import com.canetracker.service.CuttingCycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/v1/api/cutting-cycles")
public class CuttingCycleController {

    private final CuttingCycleService cuttingCycleService;

    @PostMapping("/addCuttingCycles")
    public ResponseEntity<?> addCuttingCycle(@PathVariable Long plantationId, @RequestBody CuttingCycleRequestDto cycleDto) {
        return cuttingCycleService.addCuttingCycle(plantationId, cycleDto);
    }

    @GetMapping("/getCuttingCycle")
    public ResponseEntity<?> getCuttingCycles(@PathVariable Long plantationId) {
        return cuttingCycleService.getCuttingCycles(plantationId);
    }

    @PutMapping("/updateCuttingCycle/{id}")
    public ResponseEntity<?> updateCuttingCycle(@PathVariable Long plantationId, CuttingCycleRequestDto cycleRequestDto) {
        return cuttingCycleService.updateCuttingCycle(plantationId, cycleRequestDto);
    }

    @DeleteMapping("/deleteCuttingCycle")
    public ResponseEntity<?> deleteCuttingCycle(@PathVariable Long plantationId) {
        return cuttingCycleService.deleteCuttingCycle(plantationId);
    }
}

