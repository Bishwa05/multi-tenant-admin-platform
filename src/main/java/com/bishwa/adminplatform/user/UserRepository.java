package com.bishwa.adminplatform.user;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<PlatformUser, Long> {

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<PlatformUser> findByUsernameAndActiveTrue(String username);

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    List<PlatformUser> findByTenantId(Long tenantId);
}
