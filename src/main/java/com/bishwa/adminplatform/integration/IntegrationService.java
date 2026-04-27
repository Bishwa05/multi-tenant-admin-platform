package com.bishwa.adminplatform.integration;

import com.bishwa.adminplatform.tenant.TenantContext;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class IntegrationService {

    private final IntegrationConfigRepository integrationConfigRepository;
    private final Map<String, IntegrationProvider> providers;

    public IntegrationService(IntegrationConfigRepository integrationConfigRepository,
                              List<IntegrationProvider> providerImplementations) {
        this.integrationConfigRepository = integrationConfigRepository;
        this.providers = providerImplementations.stream()
                .collect(Collectors.toMap(IntegrationProvider::providerKey, Function.identity()));
    }

    public IntegrationConfig create(String provider, String endpoint) {
        Long tenantId = currentTenantId();

        if (!providers.containsKey(provider)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported provider: " + provider);
        }

        IntegrationConfig config = new IntegrationConfig();
        config.setTenantId(tenantId);
        config.setProvider(provider);
        config.setEndpoint(endpoint);
        config.setActive(true);

        return integrationConfigRepository.save(config);
    }

    public List<IntegrationConfig> list() {
        return integrationConfigRepository.findByTenantId(currentTenantId());
    }

    public IntegrationResult trigger(Long integrationId) {
        Long tenantId = currentTenantId();
        IntegrationConfig config = integrationConfigRepository.findByIdAndTenantId(integrationId, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Integration not found"));

        if (!config.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Integration is inactive");
        }

        IntegrationProvider provider = providers.get(config.getProvider());
        Map<String, Object> payload = new HashMap<>();
        payload.put("tenantId", tenantId);
        payload.put("integrationId", integrationId);
        payload.put("event", "ADMIN_PLATFORM_SYNC");

        return provider.push(config, payload);
    }

    private Long currentTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tenant context is required");
        }
        return tenantId;
    }
}
