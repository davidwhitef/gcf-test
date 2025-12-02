package com.example.enums;

/**
 * Enum representing the type of previous save result.
 */
public enum EnumPreviousSaveType {
    /**
     * No previous values were found valid.
     */
    NONE,

    /**
     * Some previous values were valid, but not all.
     */
    PARTIAL,

    /**
     * All previous values were valid.
     */
    COMPLETE
}
