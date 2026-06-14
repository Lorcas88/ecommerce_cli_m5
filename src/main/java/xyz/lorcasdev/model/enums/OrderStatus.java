package xyz.lorcasdev.model.enums;

public enum OrderStatus {
    PENDING("Pendiente"),
    IN_PROGRESS("En progreso"),
    COMPLETED("Completada"),
    CONFIRMED("Confirmada"),
    CANCELLED("Cancelada");

    private final String tag;

    OrderStatus(String tag) {
        this.tag = tag;
    }

    public String getTag() {
        return tag;
    }

    public static OrderStatus fromDb(String value) {
        return OrderStatus.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }

    @Override
    public String toString() {
        return tag;
    }
}
