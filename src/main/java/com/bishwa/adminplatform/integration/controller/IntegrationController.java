package com.bishwa.adminplatform.integration.controller;

import com.bishwa.adminplatform.integration.IntegrationConfig;
import com.bishwa.adminplatform.integration.IntegrationResult;
import com.bishwa.adminplatform.integration.IntegrationService;
import com.bishwa.adminplatform.security.TenantAccessValidator;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/integrations")
@Validated
public class IntegrationController {

    private final IntegrationService integrationService;
    private final TenantAccessValidator tenantAccessValidator;

    public IntegrationController(IntegrationService integrationService,
                                 TenantAccessValidator tenantAccessValidator) {
        this.integrationService = integrationService;
        this.tenantAccessValidator = tenantAccessValidator;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('INTEGRATION_MANAGE')")
    public IntegrationConfigResponse create(@RequestBody CreateIntegrationRequest request) {
        tenantAccessValidator.validateCurrentTenantAccess();
        IntegrationConfig config = integrationService.create(request.provider(), request.endpoint());
        return IntegrationConfigResponse.from(config);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('INTEGRATION_MANAGE')")
    public List<IntegrationConfigResponse> list() {
        tenantAccessValidator.validateCurrentTenantAccess();
        return integrationService.list().stream().map(IntegrationConfigResponse::from).toList();
    }

    @PostMapping("/{id}/trigger")
    @PreAuthorize("hasAuthority('INTEGRATION_EXECUTE')")
    public IntegrationResult trigger(@PathVariable Long id) {
        tenantAccessValidator.validateCurrentTenantAccess();
        return integrationService.trigger(id);
    }

    public record CreateIntegrationRequest(@NotBlank String provider, @NotBlank String endpoint) {
    }

    public record IntegrationConfigResponse(Long id, Long tenantId, String provider, String endpoint, boolean active) {

        static IntegrationConfigResponse from(IntegrationConfig config) {
            return new IntegrationConfigResponse(
                    config.getId(),
                    config.getTenantId(),
                    config.getProvider(),
                    config.getEndpoint(),
                    config.isActive());
        }
    }
}
