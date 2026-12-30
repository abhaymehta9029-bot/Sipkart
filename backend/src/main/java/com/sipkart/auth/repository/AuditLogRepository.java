package com.sipkart.auth.repository;

import com.sipkart.auth.entity.AuditLogEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    List<AuditLogEntity> findTop20ByOrderByCreatedAtDesc();
}
