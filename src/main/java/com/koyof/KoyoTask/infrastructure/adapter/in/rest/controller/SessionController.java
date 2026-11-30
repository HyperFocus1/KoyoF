package com.koyof.KoyoTask.infrastructure.adapter.in.rest.controller;

import com.koyof.KoyoTask.application.port.in.GetProjectUseCase;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.LoginRequest;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.RegisterRequest;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.SessionResponse;
import com.koyof.KoyoTask.infrastructure.adapter.in.rest.dto.auth.SessionUserResponse;
import com.koyof.KoyoTask.infrastructure.security.SessionAuthenticationService;
import com.koyof.KoyoTask.infrastructure.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/session")
@RequiredArgsConstructor
public class SessionController {
    private final SessionAuthenticationService authentication;
    private final GetProjectUseCase projects;

    @GetMapping
    public SessionResponse current(@AuthenticationPrincipal UserPrincipal principal, CsrfToken csrfToken) {
        csrfToken.getToken();
        return principal == null
                ? SessionResponse.anonymous()
                : authenticated(principal);
    }

    @PostMapping("/login")
    public SessionResponse login(@Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        UserPrincipal principal = authentication.login(request, httpRequest, httpResponse);
        return authenticated(principal);
    }

    @PostMapping("/register")
    public SessionResponse register(@Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        UserPrincipal principal = authentication.register(request, httpRequest, httpResponse);
        return authenticated(principal);
    }

    private SessionResponse authenticated(UserPrincipal principal) {
        return SessionResponse.authenticated(
                SessionUserResponse.from(principal),
                projects.existsByUserId(principal.getId()));
    }
}
