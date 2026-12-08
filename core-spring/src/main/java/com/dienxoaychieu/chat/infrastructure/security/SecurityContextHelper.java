package com.dienxoaychieu.chat.infrastructure.security;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityContextHelper {

    private SecurityContextHelper() {}

    public static Optional<String> getAuthenticatedUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return Optional.ofNullable(authentication.getName());
    }

    public static Authentication createAuthentication(String username, RoleEnum role, Object details) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (role != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
            role.getPermissions().forEach(p -> authorities.add(new SimpleGrantedAuthority(p.name())));
        }

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(username, null, authorities);

        if (details != null) {
            auth.setDetails(details);
        }
        return auth;
    }

    public static void setAuthentication(String username, RoleEnum role, Object details) {
        SecurityContextHolder.getContext().setAuthentication(
                createAuthentication(username, role, details)
        );
    }

    public static void runAsUser(String username, RoleEnum role, Runnable action) {
        setAuthentication(username, role, null);
        try {
            action.run();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
