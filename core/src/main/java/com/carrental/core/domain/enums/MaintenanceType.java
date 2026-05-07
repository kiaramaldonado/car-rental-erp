package com.carrental.core.domain.enums;

public enum MaintenanceType {
    OIL_CHANGE("Cambio de Aceite"),
    TIRE_ROTATION("Rotación de Neumáticos"),
    TIRE_REPLACEMENT("Cambio de Neumáticos"),
    BRAKE_SERVICE("Servicio de Frenos"),
    ENGINE_SERVICE("Servicio de Motor"),
    TRANSMISSION_SERVICE("Servicio de Transmisión"),
    ELECTRICAL("Sistema Eléctrico"),
    BODY_REPAIR("Reparación de Carrocería"),
    INSPECTION("Inspección"),
    CLEANING("Limpieza / Detallado"),
    AIR_CONDITIONING("Aire Acondicionado"),
    BATTERY_REPLACEMENT("Cambio de Batería"),
    FILTER_REPLACEMENT("Cambio de Filtros"),
    OTHER("Otro");

    private final String displayName;

    MaintenanceType(String displayName) {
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
