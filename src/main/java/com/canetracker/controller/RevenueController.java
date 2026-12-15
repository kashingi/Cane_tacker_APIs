package com.canetracker.controller;

import com.canetracker.dto.RevenueRequestDto;
import com.canetracker.service.RevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@RestController
@RequiredArgsConstructor
@CrossOrigin
@RequestMapping(path = "/v1/api/revenues")
public class RevenueController {

    private final RevenueService revenueService;

    @PostMapping(path = "/createRevenue")
    public ResponseEntity<?> createRevenue(@RequestBody RevenueRequestDto revenueDto) {
        return revenueService.createRevenue(revenueDto);
    }

    @GetMapping("/getRevenuesByPlantation/{plantationId}")
    public ResponseEntity<?> getByPlantation(@PathVariable Long plantationId) {
        return revenueService.getRevenuesByPlantation(plantationId);
    }

    @GetMapping("/getMyRevenues")
    public ResponseEntity<?> getMyRevenues() {
        return revenueService.getMyRevenues();
    }

    @GetMapping("/getRevenueById/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return revenueService.getRevenueById(id);
    }

    @PutMapping("/updateRevenue/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody RevenueRequestDto revenueDto) {
        return revenueService.updateRevenue(id, revenueDto);
    }

    @DeleteMapping("/deleteRevenue/{id}")
    public ResponseEntity<?> deleteRevenue(@PathVariable Long id) {
        return revenueService.deleteRevenue(id);
    }
}
