
package com.subsidy.subsidy_management.repository;

import com.subsidy.subsidy_management.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByApplicationIdOrderByActionDateDesc(
            Long applicationId
    );
}
