package xyz.lorcasdev.model;

import java.time.LocalDateTime;

import xyz.lorcasdev.model.enums.PaymentMethod;
import xyz.lorcasdev.model.enums.PaymentMilestone;
import xyz.lorcasdev.model.enums.PaymentStatus;
import xyz.lorcasdev.util.Validator;

public class Payment {

    private int id;
    private Order order;
    private Quote quote;
    private LocalDateTime paymentDate;
    private int amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private PaymentMilestone milestone;
    private double percentage;
    private String transactionReference;

    public Payment() {}

    public Payment(int id) {
        this.id = id;
    }

    public Payment(int id, Order order, Quote quote, LocalDateTime paymentDate, int amount,
                   PaymentMethod paymentMethod, PaymentStatus status, PaymentMilestone milestone,
                   double percentage, String transactionReference) {
        this.id = id;
        this.order = order;
        this.quote = quote;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.milestone = milestone;
        this.percentage = percentage;
        this.transactionReference = transactionReference;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        Validator.notNull(paymentDate, "payment_date");
        this.paymentDate = paymentDate;
    }

    public void setAmount(int amount) {
        Validator.positive(amount, "amount");
        this.amount = amount;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public void setMilestone(PaymentMilestone milestone) {
        this.milestone = milestone;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public int getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Quote getQuote() {
        return quote;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public int getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public PaymentMilestone getMilestone() {
        return milestone;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    @Override
    public String toString() {
        return String.format("Payment[%d] - Order: %d | Amount: $%d | Status: %s | Milestone: %s",
                id, order != null ? order.getId() : 0, amount, status, milestone);
    }
}
