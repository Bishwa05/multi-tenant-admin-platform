package com.bishwa.adminplatform.audit.controller;

import com.bishwa.adminplatform.audit.AuditLog;
import com.bishwa.adminplatform.audit.AuditLogRepository;
import com.bishwa.adminplatform.security.TenantAccessValidator;
import com.bishwa.adminplatform.tenant.TenantContext;
import java.time.Instant;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditLogRepository auditLogRepository;
    private final TenantAccessValidator tenantAccessValidator;

    public AuditController(AuditLogRepository auditLogRepository, TenantAccessValidator tenantAccessValidator) {
        this.auditLogRepository = auditLogRepository;
        this.tenantAccessValidator = tenantAccessValidator;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    public List<AuditLogResponse> list() {
        tenantAccessValidator.validateCurrentTenantAccess();
        Long tenantId = TenantContext.getTenantId();
        return auditLogRepository.findTop100ByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(AuditLogResponse::from)
                .toList();
    }

    public record AuditLogResponse(Long id,
                                   Long tenantId,
                                   String actor,
                                   String method,
                                   String path,
                                   int statusCode,
                                   String clientIp,
                                   Instant createdAt) {

        static AuditLogResponse from(AuditLog auditLog) {
            return new AuditLogResponse(
                    auditLog.getId(),
                    auditLog.getTenantId(),
                    auditLog.getActor(),
                    auditLog.getMethod(),
                    auditLog.getPath(),
                    auditLog.getStatusCode(),
                    auditLog.getClientIp(),
                    auditLog.getCreatedAt());
        }
    }
}
