
package com.subsidy.subsidy_management.service;

import com.subsidy.subsidy_management.entity.AuditLog;
import com.subsidy.subsidy_management.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog recordAction(
            Long applicationId,
            String action,
            String previousStatus,
            String newStatus,
            String performedBy,
            String details) {

        AuditLog log = new AuditLog(
                applicationId,
                action,
                previousStatus,
                newStatus,
                performedBy,
                LocalDateTime.now(),
                details
        );

        return auditLogRepository.save(log);
    }

    public List<AuditLog> getLogsForApplication(Long applicationId) {
        return auditLogRepository
                .findByApplicationIdOrderByActionDateDesc(applicationId);
    }
}