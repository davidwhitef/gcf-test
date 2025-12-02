package com.example.enums;

/**
 * Enum representing the EPS validation results.
 */
public enum EnumValidationResult {
    CORRECTED("Corregido"),
    NOT_CORRECTED("No Corregido");

    private final String value;

    EnumValidationResult(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
