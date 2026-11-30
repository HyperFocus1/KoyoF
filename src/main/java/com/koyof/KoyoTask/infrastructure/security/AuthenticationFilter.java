package com.koyof.KoyoTask.infrastructure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

/** Enforces an absolute lifetime in addition to Spring Session's idle timeout. */
@Component
public class AuthenticationFilter extends OncePerRequestFilter {
    static final String AUTHENTICATED_AT = AuthenticationFilter.class.getName() + ".AUTHENTICATED_AT";

    private final long maximumLifetimeMillis;

    public AuthenticationFilter(@Value("${app.security.absolute-session-timeout:8h}") Duration maximumLifetime) {
        if (maximumLifetime.isNegative() || maximumLifetime.isZero()) {
            throw new IllegalArgumentException("El tiempo absoluto de sesión debe ser positivo");
        }
        this.maximumLifetimeMillis = maximumLifetime.toMillis();
    }

    static void markAuthenticated(HttpServletRequest request) {
        request.getSession(true).setAttribute(AUTHENTICATED_AT, System.currentTimeMillis());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (session != null && isAuthenticated(authentication)) {
            Long authenticatedAt = (Long) session.getAttribute(AUTHENTICATED_AT);
            if (authenticatedAt == null) {
                session.setAttribute(AUTHENTICATED_AT, System.currentTimeMillis());
            } else if (System.currentTimeMillis() - authenticatedAt >= maximumLifetimeMillis) {
                session.invalidate();
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
