package com.canetracker.service;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

//Add your annotations here
public interface AuditLogService {
    void saveLog(String action, String entityName, Long entityId, String details);

    ResponseEntity<?> getAllLogs(Pageable pageable);

    ResponseEntity<?> searchLogs(String username, Pageable pageable);
}
