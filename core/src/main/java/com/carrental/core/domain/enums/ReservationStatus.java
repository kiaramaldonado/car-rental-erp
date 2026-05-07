package com.carrental.core.domain.enums;

public enum ReservationStatus {
    PENDING("Pendiente"),
    CONFIRMED("Confirmada"),
    ACTIVE("Activa"),
    COMPLETED("Completada"),
    CANCELLED("Cancelada"),
    NO_SHOW("No Presentado");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
