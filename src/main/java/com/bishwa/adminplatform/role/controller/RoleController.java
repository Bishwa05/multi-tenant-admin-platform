package com.bishwa.adminplatform.role.controller;

import com.bishwa.adminplatform.role.Role;
import com.bishwa.adminplatform.role.RoleService;
import com.bishwa.adminplatform.security.TenantAccessValidator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
@Validated
public class RoleController {

    private final RoleService roleService;
    private final TenantAccessValidator tenantAccessValidator;

    public RoleController(RoleService roleService, TenantAccessValidator tenantAccessValidator) {
        this.roleService = roleService;
        this.tenantAccessValidator = tenantAccessValidator;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_WRITE')")
    public RoleResponse create(@RequestBody CreateRoleRequest request) {
        tenantAccessValidator.validateCurrentTenantAccess();
        Role role = roleService.createRole(request.name(), request.permissionCodes());
        return RoleResponse.from(role);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_READ')")
    public List<RoleResponse> list() {
        tenantAccessValidator.validateCurrentTenantAccess();
        return roleService.listRoles().stream().map(RoleResponse::from).toList();
    }

    public record CreateRoleRequest(@NotBlank String name, @NotEmpty Set<String> permissionCodes) {
    }

    public record RoleResponse(Long id, Long tenantId, String name, Set<String> permissions) {

        static RoleResponse from(Role role) {
            Set<String> permissions = role.getPermissions().stream().map(p -> p.getCode()).collect(Collectors.toSet());
            return new RoleResponse(role.getId(), role.getTenantId(), role.getName(), permissions);
        }
    }
}
