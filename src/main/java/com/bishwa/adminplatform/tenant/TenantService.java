package com.bishwa.adminplatform.tenant;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public Tenant createTenant(String tenantKey, String name) {
        Tenant tenant = new Tenant();
        tenant.setTenantKey(tenantKey);
        tenant.setName(name);
        tenant.setActive(true);
        return tenantRepository.save(tenant);
    }

    public List<Tenant> listTenants() {
        return tenantRepository.findAll();
    }
}
