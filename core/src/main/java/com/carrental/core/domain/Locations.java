package com.carrental.core.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Canonical list of pick-up / drop-off locations the company operates from.
 * Centralised here so the desktop UI, the web UI and the business rules all
 * use the same names — avoids typos and inconsistent enum/string handling.
 */
public final class Locations {

    private Locations() {}

    public static final List<String> AVAILABLE = List.of(
            "Aeropuerto Tenerife Norte (TFN)",
            "Aeropuerto Tenerife Sur (TFS)",
            "Aeropuerto Las Palmas (LPA)",
            "Aeropuerto Lanzarote (ACE)",
            "Aeropuerto Fuerteventura (FUE)",
            "Oficina central — La Laguna"
    );

    /** Extra fee charged when the requested pickup location ≠ vehicle's current location. */
    public static final BigDecimal RELOCATION_FEE = new BigDecimal("25.00");

    /** Extra fee charged when the return location ≠ the pickup location ("one-way" rental). */
    public static final BigDecimal ONE_WAY_FEE = new BigDecimal("35.00");
}
