package com.canetracker.repository;

import com.canetracker.entity.FieldOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

//Add your annotations here
public interface FieldOperationRepository extends JpaRepository<FieldOperation, Long> {

    List<FieldOperation> findByPlantationIdAndStatusOrderByOperationDateDesc(Long plantationId, String active);

    List<FieldOperation> findByPlantationOwnerIdAndStatusOrderByOperationDateDesc(Long id, String active);

    Optional<FieldOperation> findByIdAndStatus(Long id, String active);
}
