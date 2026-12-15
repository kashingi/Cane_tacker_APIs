package com.canetracker.controller;

import com.canetracker.dto.ExpenseRequestDto;
import com.canetracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//Add your annotations here
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping(path = "/v1/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping(path = "createExpense")
    public ResponseEntity<?> createExpense(@RequestBody ExpenseRequestDto expenseDto) {
        return expenseService.createExpense(expenseDto);
    }

    @GetMapping("/getByPlantation/{plantationId}")
    public ResponseEntity<?> getByPlantation(@PathVariable Long plantationId) {
        return expenseService.getExpensesByPlantation(plantationId);
    }

    @GetMapping("/getMyExpenses")
    public ResponseEntity<?> getMyExpenses() {
        return expenseService.getMyExpenses();
    }

    @GetMapping("/getExpenseById/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return expenseService.getExpenseById(id);
    }

    @PutMapping("/updateExpense/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ExpenseRequestDto expenseDto) {
        return expenseService.updateExpense(id, expenseDto);
    }

    @DeleteMapping("/deleteExpense/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long id) {
        return expenseService.deleteExpense(id);
    }
}
