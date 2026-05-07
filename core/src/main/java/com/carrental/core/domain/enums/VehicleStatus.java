package com.carrental.core.domain.enums;

public enum VehicleStatus {
    AVAILABLE("Disponible"),
    RESERVED("Reservado"),
    RENTED("Alquilado"),
    IN_MAINTENANCE("En Mantenimiento"),
    OUT_OF_SERVICE("Fuera de Servicio");

    private final String displayName;

    VehicleStatus(String displayName) {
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
