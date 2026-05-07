package com.carrental.core.services.impl;

import com.carrental.core.domain.User;
import com.carrental.core.ports.UserRepository;
import com.carrental.core.security.AuthenticationException;
import com.carrental.core.security.PasswordEncoder;
import com.carrental.core.services.AuthService;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthenticationException("Usuario y contraseña son obligatorios.");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationException("Usuario o contraseña incorrectos."));

        if (Boolean.FALSE.equals(user.getActive())) {
            throw new AuthenticationException("Esta cuenta está deshabilitada.");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Usuario o contraseña incorrectos.");
        }

        user.setLastLoginAt(LocalDateTime.now());
        return userRepository.save(user);
    }
}
