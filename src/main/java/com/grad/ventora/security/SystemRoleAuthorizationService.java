package com.grad.ventora.security;

import com.grad.ventora.entity.AppUser;
import com.grad.ventora.entity.SystemRole;
import com.grad.ventora.repository.UserSystemRoleRepository;
import com.grad.ventora.user.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SystemRoleAuthorizationService {
    private final AppUserService appUserService;
    private final UserSystemRoleRepository userSystemRoleRepository;

    public AppUser requireSystemAdmin(Jwt jwt) {
        AppUser user = appUserService.synchronizeFrom(jwt);
        if (!userSystemRoleRepository.existsByUserIdAndRole(user.getId(), SystemRole.SYSTEM_ADMIN)) {
            throw new AccessDeniedException("System administrator privileges are required.");
        }
        return user;
    }
}
