package com.canetracker.repository;

import com.canetracker.entity.Revenue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

//Add your annotations here
public interface RevenueRepository extends JpaRepository<Revenue, Long> {

    List<Revenue> findByPlantationIdAndStatusOrderByTransactionDateDesc(Long plantationId, String active);

    List<Revenue> findByPlantationOwnerIdAndStatusOrderByTransactionDateDesc(Long id, String active);

    Optional<Revenue> findByIdAndStatus(Long id, String active);
}
