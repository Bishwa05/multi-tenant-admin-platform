package com.bishwa.adminplatform.integration;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegrationConfigRepository extends JpaRepository<IntegrationConfig, Long> {

    List<IntegrationConfig> findByTenantId(Long tenantId);

    Optional<IntegrationConfig> findByIdAndTenantId(Long id, Long tenantId);
}
