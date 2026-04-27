package com.bishwa.adminplatform.role;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    @EntityGraph(attributePaths = "permissions")
    List<Role> findByTenantIdAndNameIn(Long tenantId, Collection<String> names);

    @EntityGraph(attributePaths = "permissions")
    Optional<Role> findByTenantIdAndName(Long tenantId, String name);

    @EntityGraph(attributePaths = "permissions")
    List<Role> findByTenantId(Long tenantId);
}
