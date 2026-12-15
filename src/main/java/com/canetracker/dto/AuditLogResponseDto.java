package com.canetracker.dto;

import lombok.Data;

import java.time.Instant;

//Add your annotations here
@Data
public class AuditLogResponseDto {
    private Long id;
    private String username;
    private String action;
    private String entityName;
    private Long entityId;
    private String details;
    private String ipAddress;
    private Instant createdAt;
}
