package com.offerdesk.offer_desk.logging;

import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditActorResolver {

    public record Actor(Long id, AuditRole role) {}

    private final AdminUserRepository adminUserRepository;
    private final StudentUserRepository studentUserRepository;

    public Optional<Actor> current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.empty();
        }

        String username = authentication.getName();
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return adminUserRepository
                    .findByUsernameIgnoreCase(username)
                    .map(user -> new Actor(user.getId(), AuditRole.ADMIN));
        }
        if (hasRole(authentication, "ROLE_STUDENT")) {
            return studentUserRepository
                    .findByUsernameIgnoreCase(username)
                    .map(user -> new Actor(user.getId(), AuditRole.STUDENT));
        }
        return Optional.empty();
    }

    private static boolean hasRole(Authentication authentication, String role) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
