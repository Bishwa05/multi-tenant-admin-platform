package com.bishwa.adminplatform.security;

import com.bishwa.adminplatform.tenant.TenantContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TenantAccessValidator {

    public void validateCurrentTenantAccess() {
        Long requestTenantId = TenantContext.getTenantId();
        if (requestTenantId == null) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new AccessDeniedException("No authenticated principal");
        }

        boolean platformAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("PLATFORM_ADMIN"::equals);
        if (platformAdmin) {
            return;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof PlatformPrincipal platformPrincipal)) {
            throw new AccessDeniedException("Unsupported principal");
        }

        if (!requestTenantId.equals(platformPrincipal.getTenantId())) {
            throw new AccessDeniedException("Tenant access denied");
        }
    }
}
