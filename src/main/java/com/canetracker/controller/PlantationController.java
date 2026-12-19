package com.canetracker.controller;

import com.canetracker.dto.PlantationRequestDto;
import com.canetracker.service.PlantationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

//Add your annotations here
@RestController
@RequiredArgsConstructor
@CrossOrigin
@RequestMapping("/v1/api/plantations")
public class PlantationController {

    private final PlantationService plantationService;

    @PostMapping(path = "/createPlantation")
    public ResponseEntity<?> createPlantation(@RequestBody PlantationRequestDto plantationDto) {
        return plantationService.createPlantation(plantationDto);
    }

    @GetMapping(path = "/getAllPlantations")
    public ResponseEntity<?> getAllPlantations() {

        return plantationService.getAllPlantations();
    }

    @GetMapping("/getPlantationById/{id}")
    public ResponseEntity<?> getPlantationById(@PathVariable Long id) {
        return plantationService.getPlantationById(id);
    }

    @PutMapping("/updatePlantation/{id}")
    public ResponseEntity<?> updatePlantation(@PathVariable Long id, @RequestBody PlantationRequestDto plantationDto) {
        return plantationService.updatePlantation(id, plantationDto);
    }

    @PutMapping("/activatePlantation/{id}")
    public ResponseEntity<?> activatePlantation(@PathVariable Long id) {
        return plantationService.activatePlantation(id);
    }

    @PutMapping("/deactivatePlantation/{id}")
    public ResponseEntity<?> deactivatePlantation(@PathVariable Long id) {
        return plantationService.deactivatePlantation(id);
    }
}
