package com.canetracker.serviceImpl;

import com.canetracker.constants.CanetrackConstants;
import com.canetracker.dto.AuditLogResponseDto;
import com.canetracker.entity.AuditLog;
import com.canetracker.repository.AuditLogRepository;
import com.canetracker.service.AuditLogService;
import com.canetracker.utils.CaneTrackUtils;
import com.canetracker.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

//Add your annotations here
@Service
@Slf4j
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;


    @Override
    public void saveLog(String action, String entityName, Long entityId, String details) {
        try {
            AuditLog logEntry = new AuditLog();
            logEntry.setUsername(SecurityUtils.getCurrentUser() != null ? SecurityUtils.getCurrentUser() : "SYSTEM");
            logEntry.setAction(action);
            logEntry.setEntityName(entityName);
            logEntry.setEntityId(entityId);
            logEntry.setDetails(details);
            // ipAddress can be added later from request

            auditLogRepository.save(logEntry);
        } catch (Exception ex) {
            log.error("Failed to save audit log: {}", ex.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> getAllLogs(Pageable pageable) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Page<AuditLogResponseDto> page = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                    .map(this::mapToDto);

            return CaneTrackUtils.getResponseEntity("Audit logs retrieved successfully", page, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<?> searchLogs(String username, Pageable pageable) {
        try {
            if (!SecurityUtils.isAdmin()) {
                return CaneTrackUtils.getResponseEntity(CanetrackConstants.UNAUTHORIZED_ACCESS, HttpStatus.FORBIDDEN);
            }

            Page<AuditLogResponseDto> page = auditLogRepository
                    .findByUsernameContainingIgnoreCaseOrderByCreatedAtDesc(username, pageable)
                    .map(this::mapToDto);

            return CaneTrackUtils.getResponseEntity("Audit logs retrieved successfully", page, HttpStatus.OK);
        } catch (Exception ex) {
            log.info(ex.getMessage());
        }
        return CaneTrackUtils.getResponseEntity(CanetrackConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private AuditLogResponseDto mapToDto(AuditLog log) {
        AuditLogResponseDto dto = new AuditLogResponseDto();
        dto.setId(log.getId());
        dto.setUsername(log.getUsername());
        dto.setAction(log.getAction());
        dto.setEntityName(log.getEntityName());
        dto.setEntityId(log.getEntityId());
        dto.setDetails(log.getDetails());
        dto.setIpAddress(log.getIpAddress());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }
}
