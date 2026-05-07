package com.carrental.presentation.session;

import com.carrental.core.domain.User;
import com.carrental.core.domain.enums.Permission;
import org.springframework.stereotype.Component;

/**
 * Singleton holder for the currently logged-in user.
 * Controllers inject this to check permissions.
 */
@Component
public class UserSession {

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public boolean has(Permission permission) {
        return currentUser != null && currentUser.has(permission);
    }

    public void clear() {
        currentUser = null;
    }
}
