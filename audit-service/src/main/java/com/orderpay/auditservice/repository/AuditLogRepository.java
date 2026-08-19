package com.orderpay.auditservice.repository;

import com.orderpay.auditservice.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByOrderId(Long orderId);

    List<AuditLog> findByAction(String action);

    List<AuditLog> findByPerformedBy(Long performedBy);
}