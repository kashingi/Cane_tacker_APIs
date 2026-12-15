package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.ExpenseRequestDto;
import com.canetracker.dto.ExpenseResponseDto;
import com.canetracker.entity.CuttingCycle;
import com.canetracker.entity.Expense;
import com.canetracker.entity.Plantation;
import com.canetracker.entity.User;
import com.canetracker.repository.CuttingCycleRepository;
import com.canetracker.repository.ExpenseRepository;
import com.canetracker.repository.PlantationRepository;
import com.canetracker.repository.UserRepository;
import com.canetracker.service.ExpenseService;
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
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final PlantationRepository plantationRepository;
    private final CuttingCycleRepository cuttingCycleRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public ResponseEntity<?> createExpense(ExpenseRequestDto expenseDto) {
        try {
            Optional<Plantation> optionalPlantation = plantationRepository.findById(expenseDto.getPlantationId());
            if (optionalPlantation.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Plantation not found", HttpStatus.NOT_FOUND);
            }

            Plantation plantation = optionalPlantation.get();

            boolean isOwnerOfThis = plantation.getOwner() != null
                    && plantation.getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Expense expense = new Expense();
            expense.setPlantation(plantation);
            expense.setCategory(expenseDto.getCategory().trim().toUpperCase());
            expense.setDescription(expenseDto.getDescription());
            expense.setTransactionDate(expenseDto.getTransactionDate());
            expense.setAmount(expenseDto.getAmount());
            expense.setStatus("ACTIVE");

            if (expenseDto.getCuttingCycleId() != null) {
                Optional<CuttingCycle> cycleOpt = cuttingCycleRepository.findById(expenseDto.getCuttingCycleId());
                if (cycleOpt.isPresent() && cycleOpt.get().getPlantation().getId().equals(plantation.getId())) {
                    expense.setCuttingCycle(cycleOpt.get());
                }
            }

            Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            currentUser.ifPresent(expense::setCreatedBy);

            expenseRepository.save(expense);

            return CaneTrackUtils.getResponseEntity("Expense recorded successfully", HttpStatus.CREATED);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getExpensesByPlantation(Long plantationId) {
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

            List<ExpenseResponseDto> list = expenseRepository.findByPlantationIdAndStatusOrderByTransactionDateDesc(plantationId, "ACTIVE")
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Expenses retrieved successfully", list, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getMyExpenses() {
        try {
            if (!SecurityUtils.isOwner() && !SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }
            Optional<User> currentUser = userRepository.findByEmail(SecurityUtils.getCurrentUser());
            if (currentUser.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }

            List<ExpenseResponseDto> list = expenseRepository
                    .findByPlantationOwnerIdAndStatusOrderByTransactionDateDesc(currentUser.get().getId(), "ACTIVE")
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());

            return CaneTrackUtils.getResponseEntity("Expenses retrieved successfully", list, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> getExpenseById(Long id) {
        try {
            Optional<Expense> optional = expenseRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Expense not found", HttpStatus.NOT_FOUND);
            }
            Expense expense = optional.get();
            boolean isOwnerOfThis = expense.getPlantation().getOwner() != null && expense.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            return CaneTrackUtils.getResponseEntity("Expense retrieved successfully", mapToResponse(expense), HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> updateExpense(Long id, ExpenseRequestDto expenseDto) {
        try {
            Optional<Expense> optional = expenseRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Expense not found", HttpStatus.NOT_FOUND);
            }
            Expense expense = optional.get();
            boolean isOwnerOfThis = expense.getPlantation().getOwner() != null && expense.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            expense.setCategory(expenseDto.getCategory().trim().toUpperCase());
            expense.setDescription(expenseDto.getDescription());
            expense.setTransactionDate(expenseDto.getTransactionDate());
            expense.setAmount(expenseDto.getAmount());

            if (expenseDto.getCuttingCycleId() != null) {
                Optional<CuttingCycle> cycleOpt = cuttingCycleRepository.findById(expenseDto.getCuttingCycleId());
                cycleOpt.ifPresent(expense::setCuttingCycle);
            }

            expenseRepository.save(expense);

            return CaneTrackUtils.getResponseEntity("Expense updated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteExpense(Long id) {
        try {
            Optional<Expense> optional = expenseRepository.findByIdAndStatus(id, "ACTIVE");
            if (optional.isEmpty()) {
                return CaneTrackUtils.getResponseEntity("Expense not found", HttpStatus.NOT_FOUND);
            }
            Expense expense = optional.get();
            boolean isOwnerOfThis = expense.getPlantation().getOwner() != null && expense.getPlantation().getOwner().getEmail().equalsIgnoreCase(SecurityUtils.getCurrentUser());

            // OWNER and ADMIN can soft-delete
            if (!SecurityUtils.isAdmin() && !isOwnerOfThis) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            expense.setStatus("INACTIVE");
            expenseRepository.save(expense);

            return CaneTrackUtils.getResponseEntity("Expense deactivated successfully", HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ExpenseResponseDto mapToResponse(Expense expense) {
        ExpenseResponseDto dto = new ExpenseResponseDto();
        dto.setId(expense.getId());
        dto.setPlantationId(expense.getPlantation().getId());
        dto.setPlantationName(expense.getPlantation().getLocationName());
        if (expense.getCuttingCycle() != null) {
            dto.setCuttingCycleId(expense.getCuttingCycle().getId());
            dto.setCycleType(expense.getCuttingCycle().getCycleType());
        }
        dto.setCategory(expense.getCategory());
        dto.setDescription(expense.getDescription());
        dto.setTransactionDate(expense.getTransactionDate());
        dto.setAmount(expense.getAmount());
        dto.setStatus(expense.getStatus());
        dto.setCreatedAt(expense.getCreatedAt());
        return dto;
    }
}
