package xyz.lorcasdev.model.enums;

public enum PaymentStatus {
	PENDING("Pendiente"),
    PAID("Pagado"),
    FAILED("Fallido"),
	REFUNDED("Reembolsado");
 
    private final String tag;
 
    PaymentStatus(String tag) {
        this.tag = tag;
    }
 
    public String getTag() {
        return tag;
    }

    public static PaymentStatus fromDb(String value) {
        return PaymentStatus.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
 
    @Override
    public String toString() {
        return tag;
    }
}
