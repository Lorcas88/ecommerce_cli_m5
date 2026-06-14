package xyz.lorcasdev.model.enums;

public enum DiscountType {
	PERCENTAGE("Porcentaje"),
    FIXED("Monto fijo"),
    NONE("Sin descuento");
 
    private final String tag;
 
    DiscountType(String tag) {
        this.tag = tag;
    }
 
    public String getTag() {
        return tag;
    }

    public static DiscountType fromDb(String value) {
        return DiscountType.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
 
    @Override
    public String toString() {
        return tag;
    }
}
