package com.bishwa.adminplatform.user.controller;

import com.bishwa.adminplatform.security.TenantAccessValidator;
import com.bishwa.adminplatform.user.PlatformUser;
import com.bishwa.adminplatform.user.UserService;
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
@RequestMapping("/api/users")
@Validated
public class UserController {

    private final UserService userService;
    private final TenantAccessValidator tenantAccessValidator;

    public UserController(UserService userService, TenantAccessValidator tenantAccessValidator) {
        this.userService = userService;
        this.tenantAccessValidator = tenantAccessValidator;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USER_WRITE')")
    public UserResponse create(@RequestBody CreateUserRequest request) {
        tenantAccessValidator.validateCurrentTenantAccess();
        PlatformUser user = userService.createUser(request.username(), request.password(), request.roleNames());
        return UserResponse.from(user);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    public List<UserResponse> list() {
        tenantAccessValidator.validateCurrentTenantAccess();
        return userService.listUsers().stream().map(UserResponse::from).toList();
    }

    public record CreateUserRequest(@NotBlank String username, @NotBlank String password, @NotEmpty Set<String> roleNames) {
    }

    public record UserResponse(Long id, Long tenantId, String username, Set<String> roles) {

        static UserResponse from(PlatformUser user) {
            Set<String> roles = user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet());
            return new UserResponse(user.getId(), user.getTenantId(), user.getUsername(), roles);
        }
    }
}
