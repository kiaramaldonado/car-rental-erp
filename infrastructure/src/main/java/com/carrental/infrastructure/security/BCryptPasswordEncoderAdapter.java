package com.carrental.infrastructure.security;

import com.carrental.core.security.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Adapts Spring Security's BCryptPasswordEncoder to the core PasswordEncoder
 * port — keeps the core module free of Spring Security dependencies.
 */
public class BCryptPasswordEncoderAdapter implements PasswordEncoder {

    private final BCryptPasswordEncoder delegate = new BCryptPasswordEncoder(10);

    @Override
    public String encode(String rawPassword) {
        return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) return false;
        return delegate.matches(rawPassword, encodedPassword);
    }
}
