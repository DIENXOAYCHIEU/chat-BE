package com.dienxoaychieu.chat.infrastructure.security;

import com.dienxoaychieu.chat.modules.auth.application.port.TokenRevocationPort;
import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.dienxoaychieu.chat.common.web.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenRevocationPort tokenRevocationPort;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (jwtService.isValid(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            String username = jwtService.extractUsername(token);
            Long userId = jwtService.extractUserId(token);
            Date issuedAt = jwtService.extractIssuedAt(token);

            if (tokenRevocationPort.isTokenRevoked(userId, username, issuedAt)) {
                writeUnauthorizedResponse(response);
                return;
            }

            RoleEnum role = jwtService.extractRole(token);

            SecurityContextHelper.setAuthentication(
                    username,
                    role,
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );
        }

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorizedResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ErrorResponse error = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Phiên đăng nhập đã bị thu hồi hoặc hết hiệu lực"
        );
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }
}
