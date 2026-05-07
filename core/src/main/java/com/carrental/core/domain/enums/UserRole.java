package com.carrental.core.domain.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static com.carrental.core.domain.enums.Permission.*;

public enum UserRole {

    ADMIN("Administrador",
            EnumSet.allOf(Permission.class)),

    MANAGER("Gerente",
            EnumSet.complementOf(EnumSet.of(MANAGE_USERS))),

    AGENT("Agente de Mostrador",
            EnumSet.of(
                    VIEW_DASHBOARD,
                    VIEW_FLEET,
                    VIEW_RESERVATIONS,  MANAGE_RESERVATIONS,
                    VIEW_BILLING,
                    VIEW_CRM,           MANAGE_CRM)),

    MECHANIC("Mecánico",
            EnumSet.of(
                    VIEW_DASHBOARD,
                    VIEW_FLEET,
                    VIEW_MAINTENANCE,   MANAGE_MAINTENANCE));

    private final String displayName;
    private final Set<Permission> permissions;

    UserRole(String displayName, Set<Permission> permissions) {
        this.displayName = displayName;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public String getDisplayName() {
        return displayName;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public boolean has(Permission p) {
        return permissions.contains(p);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
