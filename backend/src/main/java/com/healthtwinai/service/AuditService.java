package com.healthtwinai.service;

import com.healthtwinai.entity.AuditLog;
import com.healthtwinai.repository.AuditLogRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String actorUserId, String actorEmail, String actorRole,
                    String action, String targetEntity, String targetId, String details, String ipAddress) {
        AuditLog log = new AuditLog(actorUserId, actorEmail, actorRole, action, targetEntity, targetId, details, ipAddress);
        auditLogRepository.save(log);
    }

    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }
}
