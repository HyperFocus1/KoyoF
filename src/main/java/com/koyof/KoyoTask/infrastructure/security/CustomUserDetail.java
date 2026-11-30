package com.koyof.KoyoTask.infrastructure.security;

import com.koyof.KoyoTask.application.port.in.GetUserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomUserDetail implements UserDetailsService {

    private final GetUserUseCase users;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String email = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        return users.getByEmail(email)
                .filter(user -> user.getPassword() != null && !user.getPassword().isBlank())
                .map(UserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
    }
}
