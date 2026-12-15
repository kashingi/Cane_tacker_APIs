package com.canetracker.service;

import com.canetracker.dto.ExpenseRequestDto;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface ExpenseService {
    ResponseEntity<?> createExpense(ExpenseRequestDto expenseDto);

    ResponseEntity<?> getExpensesByPlantation(Long plantationId);

    ResponseEntity<?> getMyExpenses();

    ResponseEntity<?> getExpenseById(Long id);

    ResponseEntity<?> updateExpense(Long id, ExpenseRequestDto expenseDto);

    ResponseEntity<?> deleteExpense(Long id);
}
