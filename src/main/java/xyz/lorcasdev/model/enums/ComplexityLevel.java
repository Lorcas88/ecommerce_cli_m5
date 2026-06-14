package xyz.lorcasdev.model.enums;

public enum ComplexityLevel {
    LOW,
    MEDIUM,
    HIGH;

    public static ComplexityLevel fromDb(String value) {
        return ComplexityLevel.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
}