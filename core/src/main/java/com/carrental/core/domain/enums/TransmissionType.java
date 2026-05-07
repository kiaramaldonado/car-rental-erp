package com.carrental.core.domain.enums;

public enum TransmissionType {
    AUTOMATIC("Automática"),
    MANUAL("Manual"),
    CVT("CVT");

    private final String displayName;

    TransmissionType(String displayName) {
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
