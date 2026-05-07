package com.carrental.core.domain.enums;

public enum InvoiceStatus {
    DRAFT("Borrador"),
    SENT("Enviada"),
    PAID("Pagada"),
    OVERDUE("Vencida"),
    CANCELLED("Cancelada"),
    REFUNDED("Reembolsada");

    private final String displayName;

    InvoiceStatus(String displayName) {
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
