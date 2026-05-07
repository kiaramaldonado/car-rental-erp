package com.carrental.core.services;

import com.carrental.core.domain.User;

public interface AuthService {
    /**
     * Returns the authenticated user. Throws AuthenticationException if
     * credentials are invalid, user not found, or account is inactive.
     */
    User authenticate(String username, String rawPassword);
}
