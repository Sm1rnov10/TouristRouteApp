package com.touristrouteapp.repository;

import com.touristrouteapp.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    boolean existsByEventId(UUID eventId);

    List<AuditLog> findByEventId(UUID eventId);

    List<AuditLog> findByEntityTypeAndEntityIdOrderByOccurredAtDesc(
            String entityType,
            Long entityId
    );

    List<AuditLog> findAllByOrderByOccurredAtDesc();

    List<AuditLog> findByOperationOrderByOccurredAtDesc(
            String operation
    );

    List<AuditLog> findByEntityTypeOrderByOccurredAtDesc(
            String entityType
    );
}