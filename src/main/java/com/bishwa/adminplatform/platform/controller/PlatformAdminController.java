package com.bishwa.adminplatform.platform.controller;

import com.bishwa.adminplatform.tenant.Tenant;
import com.bishwa.adminplatform.tenant.TenantService;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/tenants")
@Validated
public class PlatformAdminController {

    private final TenantService tenantService;

    public PlatformAdminController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
    public TenantResponse create(@RequestBody CreateTenantRequest request) {
        Tenant tenant = tenantService.createTenant(request.tenantKey(), request.name());
        return TenantResponse.from(tenant);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PLATFORM_ADMIN')")
    public List<TenantResponse> list() {
        return tenantService.listTenants().stream().map(TenantResponse::from).toList();
    }

    public record CreateTenantRequest(@NotBlank String tenantKey, @NotBlank String name) {
    }

    public record TenantResponse(Long id, String tenantKey, String name, boolean active) {

        static TenantResponse from(Tenant tenant) {
            return new TenantResponse(tenant.getId(), tenant.getTenantKey(), tenant.getName(), tenant.isActive());
        }
    }
}
