package xyz.lorcasdev.model.enums;

public enum QuoteStatus {
	DRAFT("Borrador"),
    SENT("Enviada"),
    REJECTED("Rechazada"),
    EXPIRED("Expirada"),
    APPROVED("Aprobada");
 
    private final String tag;
 
    QuoteStatus(String tag) {
        this.tag = tag;
    }
 
    public String getTag() {
        return tag;
    }

    public static QuoteStatus fromDb(String value) {
        return QuoteStatus.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return name().toLowerCase();
    }
 
    @Override
    public String toString() {
        return tag;
    }
}
