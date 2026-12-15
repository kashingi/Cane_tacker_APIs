package com.canetracker.repository;

import com.canetracker.entity.CuttingCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.nio.channels.FileChannel;
import java.util.List;
import java.util.Optional;

//Add your annotations here
public interface CuttingCycleRepository extends JpaRepository<CuttingCycle, Long> {

    List<CuttingCycle> findByPlantationIdOrderByCycleNumberAsc(Long plantationId);

    Optional<CuttingCycle> findByIdAndPlantationOwnerId(Long id, Long ownerId);

    Optional<CuttingCycle> findTopByPlantationIdOrderByCycleNumberDesc(Long plantationId);

}
