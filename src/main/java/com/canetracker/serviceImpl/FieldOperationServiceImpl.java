package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.FieldOperationRequestDto;
import com.canetracker.dto.FieldOperationResponseDto;
import com.canetracker.entity.FieldOperation;
import com.canetracker.entity.Plantation;
import com.canetracker.entity.User;
import com.canetracker.repository.CuttingCycleRepository;
import com.canetracker.repository.FieldOperationRepository;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.FieldOperationService;
import com.canetracker.utils.CaneTrackUtils;
import com.canetracker.utils.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

//Add your annotations here
@Service
@Slf4j
@RequiredArgsConstructor
public class FieldOperationServiceImpl implements  FieldOperationService{

    private final FieldOperationRepository fieldOperationRepository;
    private final PlantationRepository plantationRepository;
    private final CuttingCycleRepository cuttingCycleRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public ResponseEntity<?> addFieldOperation(FieldOperationRequestDto operationDto) {
        try {
            Optional<Plantation> optPlantation = plantationRepository.findById(operationDto.getPlantationId());
            if (optPlantation.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = optPlantation.get();
            boolean isOwner = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwner) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            FieldOperation op = new FieldOperation();
            op.setPlantation(plantation);
            op.setOperationType(operationDto.getOperationType().trim().toUpperCase());
            op.setDescription(operationDto.getDescription());
            op.setOperationDate(operationDto.getOperationDate());
            op.setCost(operationDto.getCost());
            op.setStatus("ACTIVE");

            if (operationDto.getCuttingCycleId() != null) {
                cuttingCycleRepository.findById(operationDto.getCuttingCycleId()).ifPresent(op::setCuttingCycle);
            }

            userRepository.findByEmail(SecurityUtils.getCurrentUser()).ifPresent(op::setCreatedBy);

            fieldOperationRepository.save(op);

            return CaneTrackUtils.getResponseEntity("Field operation recorded successfully", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getByPlantation(Long plantationId) {
        try {
            Optional<Plantation> opt = plantationRepository.findById(plantationId);
            if (opt.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = opt.get();
            boolean isOwner = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

//            if (!SecurityUtils.isAdmin() && !isOwner) {
//                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
//            }

            List<FieldOperationResponseDto> list = fieldOperationRepository
                    .findByPlantationIdAndStatusOrderByOperationDateDesc(plantationId, "ACTIVE")
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Field operations retrieved", list, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getMyOperations() {
        try {
            if (!SecurityUtils.isOwner() && !SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            if (currentUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            List<FieldOperationResponseDto> list = fieldOperationRepository
                    .findByPlantationOwnerIdAndStatusOrderByOperationDateDesc(currentUser.get().getId(), "ACTIVE")
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Field operations retrieved", list, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getById(Long id) {
        try {
            Optional<FieldOperation> opt = fieldOperationRepository.findByIdAndStatus(id, "ACTIVE");
            if (opt.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Field operation not found", HttpStatus.NOT_FOUND);
            }

            FieldOperation op = opt.get();
            boolean isOwner = op.getPlantation().getOwner() != null && op.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwner) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            return CaneTrackUtils.getResponseEntity("Success", mapToDto(op), HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateFieldOperation(Long id, FieldOperationRequestDto operationDto) {
        try {
            Optional<FieldOperation> opt = fieldOperationRepository.findByIdAndStatus(id, "ACTIVE");
            if (opt.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Field operation not found", HttpStatus.NOT_FOUND);
            }

            FieldOperation op = opt.get();
            boolean isOwner = op.getPlantation().getOwner() != null && op.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwner) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            op.setOperationType(operationDto.getOperationType().trim().toUpperCase());
            op.setDescription(operationDto.getDescription());
            op.setOperationDate(operationDto.getOperationDate());
            op.setCost(operationDto.getCost());

            if (operationDto.getCuttingCycleId() != null) {
                cuttingCycleRepository.findById(operationDto.getCuttingCycleId()).ifPresent(op::setCuttingCycle);
            }

            fieldOperationRepository.save(op);

            return CaneTrackUtils.getResponseEntity("Field operation updated successfully", HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteOperation(Long id) {
        try {
            Optional<FieldOperation> opt = fieldOperationRepository.findByIdAndStatus(id, "ACTIVE");
            if (opt.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Field operation not found", HttpStatus.NOT_FOUND);
            }

            FieldOperation op = opt.get();
            boolean isOwner = op.getPlantation().getOwner() != null && op.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwner) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            op.setStatus("INACTIVE");
            fieldOperationRepository.save(op);

            return CaneTrackUtils.getResponseEntity("Field operation deactivated successfully", HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private FieldOperationResponseDto mapToDto(FieldOperation op) {
        FieldOperationResponseDto dto = new FieldOperationResponseDto();
        dto.setId(op.getId());
        dto.setPlantationId(op.getPlantation().getId());
        dto.setPlantationName(op.getPlantation().getLocationName());
        if (op.getCuttingCycle() != null) {
            dto.setCuttingCycleId(op.getCuttingCycle().getId());
            dto.setCycleType(op.getCuttingCycle().getCycleType());
        }
        dto.setOperationType(op.getOperationType());
        dto.setDescription(op.getDescription());
        dto.setOperationDate(op.getOperationDate());
        dto.setCost(op.getCost());
        dto.setStatus(op.getStatus());
        dto.setCreatedAt(op.getCreatedAt());
        return dto;
    }
}
