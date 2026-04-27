package com.bishwa.adminplatform.role;

import com.bishwa.adminplatform.permission.Permission;
import com.bishwa.adminplatform.permission.PermissionRepository;
import com.bishwa.adminplatform.tenant.TenantContext;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    public Role createRole(String name, Set<String> permissionCodes) {
        Long tenantId = currentTenantId();
        List<Permission> permissions = permissionRepository.findByCodeIn(permissionCodes);
        if (permissions.size() != permissionCodes.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid permission codes in request");
        }

        Role role = new Role();
        role.setTenantId(tenantId);
        role.setName(name);
        role.setPermissions(new HashSet<>(permissions));

        return roleRepository.save(role);
    }

    public List<Role> listRoles() {
        return roleRepository.findByTenantId(currentTenantId());
    }

    private Long currentTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tenant context is required");
        }
        return tenantId;
    }
}
