package com.koyof.KoyoTask.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AuthenticationAuditListener {

    @EventListener
    public void authenticationSucceeded(AuthenticationSuccessEvent event) {
        log.info("security.authentication.success principal={} remoteAddress={}",
                safe(event.getAuthentication().getName()), remoteAddress(event.getAuthentication()));
    }

    @EventListener
    public void authenticationFailed(AbstractAuthenticationFailureEvent event) {
        log.warn("security.authentication.failure principal={} remoteAddress={} reason={}",
                safe(event.getAuthentication().getName()), remoteAddress(event.getAuthentication()),
                event.getException().getClass().getSimpleName());
    }

    @EventListener
    public void loggedOut(LogoutSuccessEvent event) {
        log.info("security.logout.success principal={}", safe(event.getAuthentication().getName()));
    }

    private String remoteAddress(Authentication authentication) {
        return authentication.getDetails() instanceof WebAuthenticationDetails details
                ? safe(details.getRemoteAddress()) : "unknown";
    }

    private String safe(String value) {
        return value == null ? "unknown" : value.replaceAll("[\\r\\n\\t]", "_");
    }
}
