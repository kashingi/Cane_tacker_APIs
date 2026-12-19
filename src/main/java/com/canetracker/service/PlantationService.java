package com.canetracker.service;

import com.canetracker.dto.PlantationRequestDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface PlantationService {
    ResponseEntity<?> createPlantation(PlantationRequestDto plantationDto);

    ResponseEntity<?> getAllPlantations();

    ResponseEntity<?> getPlantationById(Long id);

    ResponseEntity<?> updatePlantation(Long id, PlantationRequestDto plantationDto);

    ResponseEntity<?> deactivatePlantation(Long id);

    ResponseEntity<?> activatePlantation(Long id);
}
