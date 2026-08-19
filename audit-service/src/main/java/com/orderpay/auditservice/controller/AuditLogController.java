package com.orderpay.auditservice.controller;

import com.orderpay.auditservice.dto.AuditLogRequest;
import com.orderpay.auditservice.dto.AuditLogResponse;
import com.orderpay.auditservice.entity.AuditLog;
import com.orderpay.auditservice.service.AuditLogService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // CREATE AUDIT LOG
    @PostMapping
    public ResponseEntity<AuditLogResponse> createAuditLog(
            @Valid @RequestBody AuditLogRequest request) {

        AuditLog savedAuditLog =
                auditLogService.createAuditLog(request);

        return new ResponseEntity<>(
                mapToResponse(savedAuditLog),
                HttpStatus.CREATED
        );
    }

    // GET ALL AUDIT LOGS
    @GetMapping
    public ResponseEntity<List<AuditLogResponse>> getAllAuditLogs() {

        List<AuditLogResponse> responses =
                auditLogService.getAllAuditLogs()
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getAuditLogById(
            @PathVariable Long id) {

        AuditLog auditLog =
                auditLogService.getAuditLogById(id);

        return ResponseEntity.ok(mapToResponse(auditLog));
    }

    // GET BY ORDER
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogsByOrderId(
            @PathVariable Long orderId) {

        List<AuditLogResponse> responses =
                auditLogService.getAuditLogsByOrderId(orderId)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY ACTION
    @GetMapping("/action/{action}")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogsByAction(
            @PathVariable String action) {

        List<AuditLogResponse> responses =
                auditLogService.getAuditLogsByAction(action)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // GET BY USER
    @GetMapping("/performed-by/{performedBy}")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogsByPerformedBy(
            @PathVariable Long performedBy) {

        List<AuditLogResponse> responses =
                auditLogService.getAuditLogsByPerformedBy(performedBy)
                        .stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuditLog(
            @PathVariable Long id) {

        auditLogService.deleteAuditLog(id);

        return ResponseEntity.noContent().build();
    }

    private AuditLogResponse mapToResponse(AuditLog auditLog) {

        AuditLogResponse response = new AuditLogResponse();

        response.setId(auditLog.getId());
        response.setOrderId(auditLog.getOrderId());
        response.setOldStatus(auditLog.getOldStatus());
        response.setNewStatus(auditLog.getNewStatus());
        response.setAction(auditLog.getAction());
        response.setPerformedBy(auditLog.getPerformedBy());
        response.setCreatedAt(auditLog.getCreatedAt());

        return response;
    }
}