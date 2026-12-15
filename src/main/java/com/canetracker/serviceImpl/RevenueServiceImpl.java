package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.RevenueRequestDto;
import com.canetracker.dto.RevenueResponseDto;
import com.canetracker.entity.CuttingCycle;
import com.canetracker.entity.Plantation;
import com.canetracker.entity.Revenue;
import com.canetracker.entity.User;
import com.canetracker.repository.CuttingCycleRepository;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.RevenueRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.RevenueService;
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
public class RevenueServiceImpl implements RevenueService {

    private final RevenueRepository revenueRepository;
    private final PlantationRepository plantationRepository;
    private final CuttingCycleRepository cuttingCycleRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public ResponseEntity<?> createRevenue(RevenueRequestDto revenueDto) {
        try {
            Optional<Plantation> optionalPlantation = plantationRepository.findById(revenueDto.getPlantationId());
            if (optionalPlantation.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = optionalPlantation.get();

            boolean isOwnerOfThis = plantation.getOwner() != null && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Revenue revenue = new Revenue();
            revenue.setPlantation(plantation);
            revenue.setBuyerName(revenueDto.getBuyerName().trim());
            revenue.setQuantityTons(revenueDto.getQuantityTons());
            revenue.setAmount(revenueDto.getAmount());
            revenue.setTransactionDate(revenueDto.getTransactionDate());
            revenue.setStatus("ACTIVE");

            if (revenueDto.getCuttingCycleId() != null) {
                Optional<CuttingCycle> cycleOpt = cuttingCycleRepository.findById(revenueDto.getCuttingCycleId());
                if (cycleOpt.isPresent() && cycleOpt.get().getPlantation().getId().equals(plantation.getId())) {
                    revenue.setCuttingCycle(cycleOpt.get());
                }
            }

            Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            currentUser.ifPresent(revenue::setCreatedBy);

            revenueRepository.save(revenue);

            return CaneTrackUtils.getResponseEntity("Revenue recorded successfully", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getRevenuesByPlantation(Long plantationId) {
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

            List<RevenueResponseDto> list = revenueRepository
                    .findByPlantationIdAndStatusOrderByTransactionDateDesc(plantationId, "ACTIVE")
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Revenues retrieved successfully", list, HttpStatus.OK);

        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getMyRevenues() {
        try {
            if (!SecurityUtils.isOwner() && !SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }
            Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            if (currentUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            List<RevenueResponseDto> list = revenueRepository
                    .findByPlantationOwnerIdAndStatusOrderByTransactionDateDesc(currentUser.get().getId(), "ACTIVE")
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Revenues retrieved successfully", list, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getRevenueById(Long id) {
        try {
            Optional<Revenue> optional = revenueRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Revenue not found", HttpStatus.NOT_FOUND);
            }

            Revenue revenue = optional.get();
            boolean isOwnerOfThis = revenue.getPlantation().getOwner() != null && revenue.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            return CaneTrackUtils.getResponseEntity("Revenue retrieved successfully", mapToResponse(revenue), HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateRevenue(Long id, RevenueRequestDto revenueDto) {
        try {
            Optional<Revenue> optional = revenueRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Revenue not found", HttpStatus.NOT_FOUND);
            }

            Revenue revenue = optional.get();
            boolean isOwnerOfThis = revenue.getPlantation().getOwner() != null && revenue.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            revenue.setBuyerName(revenueDto.getBuyerName().trim());
            revenue.setQuantityTons(revenueDto.getQuantityTons());
            revenue.setAmount(revenueDto.getAmount());
            revenue.setTransactionDate(revenueDto.getTransactionDate());

            if (revenueDto.getCuttingCycleId() != null) {
                Optional<CuttingCycle> cycleOpt = cuttingCycleRepository.findById(revenueDto.getCuttingCycleId());
                cycleOpt.ifPresent(revenue::setCuttingCycle);
            }

            revenueRepository.save(revenue);

            return CaneTrackUtils.getResponseEntity("Revenue updated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteRevenue(Long id) {
        try {
            Optional<Revenue> optional = revenueRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Revenue not found", HttpStatus.NOT_FOUND);
            }

            Revenue revenue = optional.get();
            boolean isOwnerOfThis = revenue.getPlantation().getOwner() != null && revenue.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            revenue.setStatus("INACTIVE");
            revenueRepository.save(revenue);

            return CaneTrackUtils.getResponseEntity("Revenue deactivated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private RevenueResponseDto mapToResponse(Revenue r) {
        RevenueResponseDto dto = new RevenueResponseDto();
        dto.setId(r.getId());
        dto.setPlantationId(r.getPlantation().getId());
        dto.setPlantationName(r.getPlantation().getLocationName());

        if (r.getCuttingCycle() != null) {
            dto.setCuttingCycleId(r.getCuttingCycle().getId());
            dto.setCycleType(r.getCuttingCycle().getCycleType());
        }

        dto.setBuyerName(r.getBuyerName());
        dto.setQuantityTons(r.getQuantityTons());
        dto.setAmount(r.getAmount());
        dto.setTransactionDate(r.getTransactionDate());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }
}
