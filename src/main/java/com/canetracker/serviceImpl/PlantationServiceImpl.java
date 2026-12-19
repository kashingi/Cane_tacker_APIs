package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.PlantationRequestDto;
import com.canetracker.dto.PlantationResponseDto;
import com.canetracker.entity.Plantation;
import com.canetracker.entity.User;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.AuditLogService;
import com.canetracker.service.PlantationService;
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
@RequiredArgsConstructor
@Slf4j
public class PlantationServiceImpl implements PlantationService {

    private final PlantationRepository plantationRepository;
    private final UserRepository userRepository;
    private final CuttingCycleServiceImpl cycleService;
    private final AuditLogServiceImpl auditLogService;

    @Override
    @Transactional
    public ResponseEntity<?> createPlantation(PlantationRequestDto plantationDto) {
        try {

            if (!SecurityUtils.isAdmin()) {
                CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.UNAUTHORIZED);
            }
            Optional<User> ownerOpt = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            if (ownerOpt.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }
            User owner = ownerOpt.get();
            if (plantationRepository.existsByLocationNameIgnoreCaseAndOwnerId(plantationDto.getLocationName(), owner.getId())) {
                return CaneTrackUtils.getResponseEntity("This owner already has a plantation with the same location name.", HttpStatus.BAD_REQUEST);
            }

            Plantation plantation = new Plantation();
            plantation.setLocationName(plantationDto.getLocationName().trim());
            plantation.setTotalAcres(plantationDto.getTotalAcres());
            plantation.setLeasingStartDate(plantationDto.getLeasingStartDate());
            plantation.setStatus("ACTIVE");
            plantation.setOwner(owner);

            //Save the created plantation
            Plantation savedPlantation = plantationRepository.save(plantation);

            // After successfully creating a plantation

            auditLogService.saveLog("CREATE", "Plantation", savedPlantation.getId(),
                    "Created plantation: " + savedPlantation.getLocationName());

            return CaneTrackUtils.getResponseEntity("Plantation created successfully.", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getAllPlantations() {
        try {
            List<Plantation> plantations;

            if (SecurityUtils.isAdmin()) {
                plantations = plantationRepository.findAll();
            } else if (SecurityUtils.isOwner()){
                Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
                if (currentUser.isEmpty()) {
                    return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
                }
                plantations = plantationRepository.findByOwnerIdOrderByCreatedAtDesc(currentUser.get().getId());
            } else {
                return CaneTrackUtils.getResponseEntity("No plantations found.", List.of(), HttpStatus.OK);
            }
            List<PlantationResponseDto> response = plantations.stream().map(this::mapToResponse).collect(Collectors.toList());
            return CaneTrackUtils.getResponseEntity("Plantations retrieved successfully.", response, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getPlantationById(Long id) {
        try {
            Optional<Plantation> optional = plantationRepository.findById(id);
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = optional.get();

            // Access control
            if (!SecurityUtils.isAdmin()) {
                if (plantation.getOwner() == null || !plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser())) {
                    return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
                }
            }

            return CaneTrackUtils.getResponseEntity("Plantation retrieved successfully", mapToResponse(plantation), HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG,HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updatePlantation(Long id, PlantationRequestDto plantationDto) {
        try {
            Optional<Plantation> optional = plantationRepository.findById(id);
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = optional.get();
            boolean isOwnerOfThis = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            // Only ADMIN can re-assign owner
            if (plantationDto.getOwnerId() != null && SecurityUtils.isAdmin()) {
                Optional<User> newOwnerOpt = userRepository.findById(plantationDto.getOwnerId());
                if (newOwnerOpt.isEmpty()) {
                    return CaneTrackUtils.getResponseEntity("New owner not found", HttpStatus.BAD_REQUEST);
                }
                plantation.setOwner(newOwnerOpt.get());
            }

            plantation.setLocationName(plantationDto.getLocationName().trim());
            plantation.setTotalAcres(plantationDto.getTotalAcres());
            plantation.setLeasingStartDate(plantationDto.getLeasingStartDate());

            if (plantationDto.getStatus() != null && !plantationDto.getStatus().isBlank()) {
                plantation.setStatus(plantationDto.getStatus().trim().toUpperCase());
            }

            Plantation updatedPlantation = plantationRepository.save(plantation);

            // ========== AUDIT LOG ==========
            auditLogService.saveLog(
                    "UPDATE",
                    "Plantation",
                    updatedPlantation.getId(),
                    "Updated plantation: " + updatedPlantation.getLocationName()
            );

            return CaneTrackUtils.getResponseEntity("Plantation updated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> deactivatePlantation(Long id) {
        try {
            // Only ADMIN can delete a plantation
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<Plantation> optional = plantationRepository.findById(id);
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }
            Plantation newplantation = optional.get();
            newplantation.setStatus("INACTIVE");
            plantationRepository.save(newplantation);

            // ========== AUDIT LOG ==========
            auditLogService.saveLog(
                    "SOFT_DELETE",
                    "Plantation",
                    newplantation.getId(),
                    "Plantation marked as INACTIVE: " + newplantation.getLocationName()
            );

            return CaneTrackUtils.getResponseEntity("Plantation deactivated successfully", HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> activatePlantation(Long id) {
        try {
            // Only ADMIN can delete a plantation
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Optional<Plantation> optional = plantationRepository.findById(id);
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }
            Plantation newplantation = optional.get();
            newplantation.setStatus("ACTIVE");
            plantationRepository.save(newplantation);

            // ========== AUDIT LOG ==========
            auditLogService.saveLog(
                    "ACTIVATE",
                    "Plantation",
                    newplantation.getId(),
                    "Plantation marked as ACTIVE: " + newplantation.getLocationName()
            );

            return CaneTrackUtils.getResponseEntity("Plantation activated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ==================== MAPPER ====================
    private PlantationResponseDto mapToResponse(Plantation p) {
        PlantationResponseDto dto = new PlantationResponseDto();
        dto.setId(p.getId());
        dto.setLocationName(p.getLocationName());
        dto.setTotalAcres(p.getTotalAcres());
        dto.setLeasingStartDate(p.getLeasingStartDate());
        dto.setStatus(p.getStatus());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());

        // We keep cutting cycles out of this mapper for now
        // (will be loaded separately via CuttingCycleService)
        return dto;
    }
}
