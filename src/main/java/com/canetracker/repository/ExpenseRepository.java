package com.canetracker.repository;

import com.canetracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

//Add your annotations here
public interface ExpenseRepository extends JpaRepository<Expense, Long> {


    List<Expense> findByPlantationIdAndStatusOrderByTransactionDateDesc(Long plantationId, String active);

    List<Expense> findByPlantationOwnerIdAndStatusOrderByTransactionDateDesc(Long id, String active);

    Optional<Expense> findByIdAndStatus(Long id, String active);
}
