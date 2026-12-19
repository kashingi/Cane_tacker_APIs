package com.canetracker.controller;

import com.canetracker.dto.FieldOperationRequestDto;
import com.canetracker.service.FieldOperationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/v1/api/field-operations")
public class FieldOperationController {

    private final FieldOperationService fieldOperationService;

    @PostMapping(path = "/addFieldOperation")
    public ResponseEntity<?> create(@RequestBody FieldOperationRequestDto operationDto) {
        return fieldOperationService.addFieldOperation(operationDto);
    }

    @GetMapping("/getByPlantation/{plantationId}")
    public ResponseEntity<?> getByPlantation(@PathVariable Long plantationId) {
        return fieldOperationService.getByPlantation(plantationId);
    }

    @GetMapping("/getMyOperations")
    public ResponseEntity<?> getMyOperations() {
        return fieldOperationService.getMyOperations();
    }

    @GetMapping("/getFieldOperationById/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return fieldOperationService.getById(id);
    }

    @PutMapping("/updateFieldOperation{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody FieldOperationRequestDto operationDto) {
        return fieldOperationService.updateFieldOperation(id, operationDto);
    }

    @PutMapping("/deleteOperation/{id}")
    public ResponseEntity<?> softDelete(@PathVariable Long id) {
        return fieldOperationService.deleteOperation(id);
    }
}
