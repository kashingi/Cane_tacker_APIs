package com.canetracker.controller;

import com.canetracker.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;

//Add your annotations here
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping(path = "/v1/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping(path = "/getAllLogs")
    public ResponseEntity<?> getAllLogs(@PageableDefault(size = 20) Pageable pageable) {
        return auditLogService.getAllLogs(pageable);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchLogs(@RequestParam String username,
                                        @PageableDefault(size = 20) Pageable pageable) {
        return auditLogService.searchLogs(username, pageable);
    }
}
