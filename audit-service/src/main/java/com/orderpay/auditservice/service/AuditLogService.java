package com.orderpay.auditservice.service;

import com.orderpay.auditservice.dto.AuditLogRequest;
import com.orderpay.auditservice.entity.AuditLog;
import com.orderpay.auditservice.exception.AuditLogNotFoundException;
import com.orderpay.auditservice.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // CREATE AUDIT LOG
    public AuditLog createAuditLog(AuditLogRequest request) {

        AuditLog auditLog = new AuditLog();

        auditLog.setOrderId(request.getOrderId());
        auditLog.setOldStatus(request.getOldStatus());
        auditLog.setNewStatus(request.getNewStatus());
        auditLog.setAction(request.getAction());
        auditLog.setPerformedBy(request.getPerformedBy());

        return auditLogRepository.save(auditLog);
    }

    // GET ALL
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    // GET BY ID
    public AuditLog getAuditLogById(Long id) {

        return auditLogRepository.findById(id)
                .orElseThrow(() ->
                        new AuditLogNotFoundException(id));
    }

    // GET BY ORDER
    public List<AuditLog> getAuditLogsByOrderId(Long orderId) {
        return auditLogRepository.findByOrderId(orderId);
    }

    // GET BY ACTION
    public List<AuditLog> getAuditLogsByAction(String action) {
        return auditLogRepository.findByAction(action);
    }

    // GET BY USER
    public List<AuditLog> getAuditLogsByPerformedBy(Long performedBy) {
        return auditLogRepository.findByPerformedBy(performedBy);
    }

    // DELETE
    public void deleteAuditLog(Long id) {

        AuditLog auditLog = getAuditLogById(id);

        auditLogRepository.delete(auditLog);
    }
}