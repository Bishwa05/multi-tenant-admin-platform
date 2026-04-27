package com.bishwa.adminplatform.user;

import com.bishwa.adminplatform.role.Role;
import com.bishwa.adminplatform.role.RoleRepository;
import com.bishwa.adminplatform.tenant.TenantContext;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public PlatformUser createUser(String username, String rawPassword, Set<String> roleNames) {
        Long tenantId = currentTenantId();

        List<Role> roles = roleRepository.findByTenantIdAndNameIn(tenantId, roleNames);
        if (roles.size() != roleNames.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more roles are invalid for the tenant");
        }

        PlatformUser user = new PlatformUser();
        user.setTenantId(tenantId);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRoles(new HashSet<>(roles));
        return userRepository.save(user);
    }

    public List<PlatformUser> listUsers() {
        return userRepository.findByTenantId(currentTenantId());
    }

    private Long currentTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tenant context is required");
        }
        return tenantId;
    }
}
