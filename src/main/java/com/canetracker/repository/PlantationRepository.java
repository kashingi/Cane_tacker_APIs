package com.canetracker.repository;

import com.canetracker.entity.Plantation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

//Add your annotations here
public interface PlantationRepository extends JpaRepository<Plantation, Long> {
    boolean existsByLocationNameIgnoreCaseAndOwnerId(String locationName, Long ownerId);

    @Query("SELECT p FROM Plantation p LEFT JOIN FETCH p.cuttingCycles WHERE p.id = :id AND p.owner.id = :ownerId")
    Optional<Plantation> findByIdAndOwnerIdWithCycles(@Param("id") Long id, @Param("ownerId") Long ownerId);

    List<Plantation> findByOwnerIdOrderByCreatedAtDesc(Long id);

    Optional<Plantation> findByIdAndOwnerId(Long id, Long ownerId);
}
