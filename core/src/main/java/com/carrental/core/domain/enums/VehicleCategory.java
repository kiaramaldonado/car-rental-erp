package com.carrental.core.domain.enums;

public enum VehicleCategory {
    ECONOMY("Económico"),
    COMPACT("Compacto"),
    MIDSIZE("Mediano"),
    FULL_SIZE("Grande"),
    SUV("SUV"),
    LUXURY("Lujo"),
    VAN("Furgoneta"),
    PICKUP("Pickup"),
    ELECTRIC("Eléctrico"),
    CONVERTIBLE("Descapotable");

    private final String displayName;

    VehicleCategory(String displayName) {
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
