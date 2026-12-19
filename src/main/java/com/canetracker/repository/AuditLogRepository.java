package com.canetracker.repository;

import com.canetracker.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.nio.channels.FileChannel;

//Add your annotations here
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<AuditLog> findByUsernameContainingIgnoreCaseOrderByCreatedAtDesc(java.lang.String username, Pageable pageable);
}
