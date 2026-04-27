package com.bishwa.adminplatform.tenant;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findByTenantKeyAndActiveTrue(String tenantKey);
}
