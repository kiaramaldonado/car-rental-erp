package com.carrental.core.domain.enums;

public enum FuelType {
    GASOLINE("Gasolina"),
    DIESEL("Diésel"),
    ELECTRIC("Eléctrico"),
    HYBRID("Híbrido"),
    PLUGIN_HYBRID("Híbrido Enchufable"),
    NATURAL_GAS("Gas Natural");

    private final String displayName;

    FuelType(String displayName) {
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
