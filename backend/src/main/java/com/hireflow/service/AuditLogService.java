package com.hireflow.service;

import com.hireflow.entity.AuditLog;
import com.hireflow.entity.User;
import com.hireflow.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void record(User actor, String action, String entityType, Long entityId, String ipAddress, String detailsJson) {
        AuditLog entry = AuditLog.builder()
                .actor(actor)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .ipAddress(ipAddress)
                .detailsJson(detailsJson)
                .build();
        auditLogRepository.save(entry);
    }
}
