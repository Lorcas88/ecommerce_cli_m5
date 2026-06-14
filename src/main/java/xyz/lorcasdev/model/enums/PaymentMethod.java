package xyz.lorcasdev.model.enums;

public enum PaymentMethod {
	CASH("Efectivo"),
    BANK_TRANSFER("Transferencia"),
    DEBIT_CARD("Tarjeta débito"),
    CREDIT_CARD("Tarjeta crédito"),
    OTHER("Otro");
 
    private final String tag;
 
    PaymentMethod(String tag) {
        this.tag = tag;
    }
 
    public String getTag() {
        return tag;
    }

    public static PaymentMethod fromDb(String value) {
        return PaymentMethod.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
 
    @Override
    public String toString() {
        return tag;
    }
}
