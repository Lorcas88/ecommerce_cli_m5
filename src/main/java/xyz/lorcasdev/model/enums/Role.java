package xyz.lorcasdev.model.enums;

public enum Role {
    ADMIN,
    COMERCIAL;

    public static Role fromDb(String value) {
        return Role.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
}
