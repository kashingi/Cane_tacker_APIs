package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.CuttingCycleRequestDto;
import com.canetracker.dto.CuttingCycleResponseDto;
import com.canetracker.entity.CuttingCycle;
import com.canetracker.entity.Plantation;
import com.canetracker.repository.CuttingCycleRepository;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.CuttingCycleService;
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
public class CuttingCycleServiceImpl implements CuttingCycleService {
    private final CuttingCycleRepository cuttingCycleRepository;
    private final UserRepository userRepository;
    private final PlantationRepository plantationRepository;


    @Override
    @Transactional
    public ResponseEntity<?> addCuttingCycle(Long plantationId, CuttingCycleRequestDto cycleDto) {
        try {
            Optional<Plantation> optionalPlantation = plantationRepository.findById(plantationId);
            if (optionalPlantation.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }
            Plantation plantation = optionalPlantation.get();

            // Access control: ADMIN or the OWNER of this plantation
            boolean isOwnerOfThis = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }
            int nextCycleNumber = cuttingCycleRepository.findTopByPlantationIdOrderByCycleNumberDesc(plantationId)
                    .map(c -> c.getCycleNumber() + 1)
                    .orElse(1);

            CuttingCycle cycle = new CuttingCycle();
            cycle.setPlantation(plantation);
            cycle.setCycleType(cycleDto.getCycleType().trim().toUpperCase());
            cycle.setCycleNumber(nextCycleNumber);
            cycle.setHarvestDate(cycleDto.getHarvestDate());
            cycle.setQuantityHarvestedTons(cycleDto.getQuantityHarvestedTons());
            cycle.setNotes(cycleDto.getNotes());

            cuttingCycleRepository.save(cycle);

            return CaneTrackUtils.getResponseEntity("Cutting cycle added successfully.", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getCuttingCycles(Long plantationId) {
        try {
            Optional<Plantation> optionalPlantation = plantationRepository.findById(plantationId);
            if (optionalPlantation.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }
            Plantation plantation = optionalPlantation.get();
            boolean isOwnerOfThis = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }
            List<CuttingCycleResponseDto> cycles = cuttingCycleRepository
                    .findByPlantationIdOrderByCycleNumberAsc(plantationId)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());


            return CaneTrackUtils.getResponseEntity("Cutting cycles retrieved successfully.", cycles, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage(), ex);
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateCuttingCycle(Long cycleId, CuttingCycleRequestDto dto) {
        try {
            Optional<CuttingCycle> optionalCycle = cuttingCycleRepository.findById(cycleId);
            if (optionalCycle.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Cutting cycle not found", HttpStatus.NOT_FOUND);
            }

            CuttingCycle cycle = optionalCycle.get();
            Plantation plantation = cycle.getPlantation();

            boolean isOwnerOfThis = plantation.getOwner() != null
                    && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            // OWNER or ADMIN can update
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            cycle.setCycleType(dto.getCycleType().trim().toUpperCase());
            cycle.setHarvestDate(dto.getHarvestDate());
            cycle.setQuantityHarvestedTons(dto.getQuantityHarvestedTons());
            cycle.setNotes(dto.getNotes());

            cuttingCycleRepository.save(cycle);

            return CaneTrackUtils.getResponseEntity("Cutting cycle updated successfully", HttpStatus.OK);

        } catch (Exception ex) {
            log.error("Error updating cutting cycle: {}", ex.getMessage(), ex);
            return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteCuttingCycle(Long cycleId) {
        try {
            Optional<CuttingCycle> optionalCycle = cuttingCycleRepository.findById(cycleId);
            if (optionalCycle.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Cutting cycle not found", HttpStatus.NOT_FOUND);
            }

            CuttingCycle cycle = optionalCycle.get();
            Plantation plantation = cycle.getPlantation();

            boolean isOwnerOfThis = plantation.getOwner() != null
                    && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            // OWNER or ADMIN can soft-delete
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            cycle.setStatus("INACTIVE");
            cuttingCycleRepository.save(cycle);

            return CaneTrackUtils.getResponseEntity("Cutting cycle deactivated successfully", HttpStatus.OK);

        } catch (Exception ex) {
            log.error("Error soft-deleting cutting cycle: {}", ex.getMessage(), ex);
            return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    private CuttingCycleResponseDto mapToResponse(CuttingCycle c) {
        CuttingCycleResponseDto dto = new CuttingCycleResponseDto();
        dto.setId(c.getId());
        dto.setCycleType(c.getCycleType());
        dto.setCycleNumber(c.getCycleNumber());
        dto.setHarvestDate(c.getHarvestDate());
        dto.setQuantityHarvestedTons(c.getQuantityHarvestedTons());
        dto.setNotes(c.getNotes());
        dto.setCreatedAt(c.getCreatedAt());
        return dto;
    }
}
