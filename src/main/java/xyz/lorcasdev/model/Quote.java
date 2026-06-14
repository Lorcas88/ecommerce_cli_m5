package xyz.lorcasdev.model;

import java.time.LocalDateTime;

import xyz.lorcasdev.model.enums.DiscountType;
import xyz.lorcasdev.model.enums.QuoteStatus;
import xyz.lorcasdev.util.Validator;

public class Quote {

    private int id;
    private Customer customer;
    private int userId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private QuoteStatus status;
    private DiscountType discountType;
    private int discountValue;
    private int discountAmount;
    private int subtotal;
    private int total;
    private double estimatedHours;
    private LocalDateTime createdAt;
    private LocalDateTime validUntil;

    public Quote() {}

    public Quote(int id) {
        this.id = id;
    }

    public Quote(Customer customer, QuoteStatus status, DiscountType discountType, int discountValue, int discountAmount, int subtotal, int total, LocalDateTime validUntil) {
        this.customer = customer;
        this.status = status;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.discountAmount = discountAmount;
        this.subtotal = subtotal;
        this.total = total;
        this.validUntil = validUntil;
    }

    public Quote(int id, Customer customer, String guestName, String guestEmail, String guestPhone, QuoteStatus status, DiscountType discountType, int discountValue, int discountAmount, int subtotal, int total, double estimatedHours, LocalDateTime createdAt, LocalDateTime validUntil) {
        this.id = id;
        this.customer = customer;
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.guestPhone = guestPhone;
        this.status = status;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.discountAmount = discountAmount;
        this.subtotal = subtotal;
        this.total = total;
        this.estimatedHours = estimatedHours;
        this.createdAt = createdAt;
        this.validUntil = validUntil;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public void setDiscountValue(int discountValue) {
        this.discountValue = discountValue;
    }

    public void setDiscountAmount(int discountAmount) {
        this.discountAmount = discountAmount;
    }

    public void setSubtotal(int subtotal) {
        Validator.notNegative(subtotal, "subtotal");
        this.subtotal = subtotal;
    }

    public void setTotal(int total) {
        Validator.notNegative(total, "total");
        this.total = total;
    }

    public void setEstimatedHours(double estimatedHours) {
        Validator.notNegative(estimatedHours, "horas estimadas");
        this.estimatedHours = estimatedHours;
    }

    public void setValidUntil(LocalDateTime validUntil) {
        this.validUntil = validUntil;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getUserId() {
        return userId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public int getDiscountValue() {
        return discountValue;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public int getTotal() {
        return total;
    }

    public double getEstimatedHours() {
        return estimatedHours;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    @Override
    public String toString() {
        return String.format("Quote[%d] - Status: %s | Total: $%d", id, status, total);
    }
}
