package com.canetracker.service;

import com.canetracker.dto.FieldOperationRequestDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface FieldOperationService {

    ResponseEntity<?> addFieldOperation(FieldOperationRequestDto operationDto);

    ResponseEntity<?> getByPlantation(Long plantationId);

    ResponseEntity<?> getMyOperations();

    ResponseEntity<?> getById(Long id);

    ResponseEntity<?> updateFieldOperation(Long id, FieldOperationRequestDto operationDto);

    ResponseEntity<?> deleteOperation(Long id);
}
