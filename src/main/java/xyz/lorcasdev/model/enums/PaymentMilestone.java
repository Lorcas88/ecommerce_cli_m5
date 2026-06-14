package xyz.lorcasdev.model.enums;

public enum PaymentMilestone {
    INITIAL("initial", "Pago inicial", 30.0),
    PROGRESS_50("progress_50", "Pago avance", 30.0),
    PROGRESS_100("progress_100", "Pago final", 40.0);

    private final String dbValue;
    private final String displayName;
    private final double percentage;

    PaymentMilestone(String dbValue, String displayName, double percentage) {
        this.dbValue = dbValue;
        this.displayName = displayName;
        this.percentage = percentage;
    }

    public String getDbValue() {
        return dbValue;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getTag() {
        return displayName + " (" + (int) percentage + "%)";
    }

    public static PaymentMilestone fromDb(String value) {
        return PaymentMilestone.valueOf(value.toUpperCase());
    }

    public String toDb() {
        return dbValue;
    }

    @Override
    public String toString() {
        return getTag();
    }
}
