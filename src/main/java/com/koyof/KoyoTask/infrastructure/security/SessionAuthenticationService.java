package com.koyof.KoyoTask.infrastructure.security;

import com.koyof.KoyoTask.application.port.in.CreateUserUseCase;
import com.koyof.KoyoTask.domain.model.User;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.LoginRequest;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SessionAuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final SecurityContextRepository securityContextRepository;
    private final CsrfTokenRepository csrfTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final CreateUserUseCase createUser;

    public UserPrincipal login(LoginRequest request, HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        return authenticate(normalizeEmail(request.email()), request.password(), httpRequest, httpResponse);
    }

    public UserPrincipal register(RegisterRequest request, HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        User user = User.builder()
                .email(normalizeEmail(request.email()))
                .name(request.name())
                .lastName(request.lastName())
                .password(passwordEncoder.encode(request.password()))
                .build();
        createUser.create(user);
        return authenticate(user.getEmail(), request.password(), httpRequest, httpResponse);
    }

    private UserPrincipal authenticate(String email, String password, HttpServletRequest request,
            HttpServletResponse response) {
        UsernamePasswordAuthenticationToken credentials =
                UsernamePasswordAuthenticationToken.unauthenticated(email, password);
        credentials.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        Authentication authentication = authenticationManager.authenticate(credentials);

        try {
            sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            AuthenticationFilter.markAuthenticated(request);
            securityContextRepository.saveContext(context, request, response);
            rotateCsrfToken(request, response);
            return (UserPrincipal) authentication.getPrincipal();
        } catch (RuntimeException exception) {
            SecurityContextHolder.clearContext();
            throw exception;
        }
    }

    private void rotateCsrfToken(HttpServletRequest request, HttpServletResponse response) {
        csrfTokenRepository.saveToken(null, request, response);
        CsrfToken token = csrfTokenRepository.generateToken(request);
        csrfTokenRepository.saveToken(token, request, response);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
