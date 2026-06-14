package xyz.lorcasdev.model;

import java.time.LocalDateTime;

import xyz.lorcasdev.model.enums.OrderStatus;
import xyz.lorcasdev.util.Validator;

public class Order {

    private int id;
    private Customer customer;
    private Quote quote;
    private int userId;
    private OrderStatus status;
    private int subtotal;
    private int discountAmount;
    private int total;
    private LocalDateTime createdAt;
    private LocalDateTime startDate;
    private LocalDateTime estimatedDeliveryDate;

    public Order() {}

    public Order(int id) {
        this.id = id;
    }

    public Order(Customer customer, Quote quote, OrderStatus status, int subtotal, int discountAmount, int total, LocalDateTime startDate, LocalDateTime estimatedDeliveryDate) {
        this.customer = customer;
        this.quote = quote;
        this.status = status;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.total = total;
        this.startDate = startDate;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public Order(int id, Customer customer, Quote quote, OrderStatus status, int subtotal, int discountAmount, int total, LocalDateTime createdAt, LocalDateTime startDate, LocalDateTime estimatedDeliveryDate) {
        this.id = id;
        this.customer = customer;
        this.quote = quote;
        this.status = status;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.total = total;
        this.createdAt = createdAt;
        this.startDate = startDate;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void setSubtotal(int subtotal) {
        Validator.notNegative(subtotal, "subtotal");
        this.subtotal = subtotal;
    }

    public void setDiscountAmount(int discountAmount) {
        Validator.notNegative(discountAmount, "discount_amount");
        this.discountAmount = discountAmount;
    }

    public void setTotal(int total) {
        Validator.notNegative(total, "total");
        this.total = total;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public void setEstimatedDeliveryDate(LocalDateTime estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Quote getQuote() {
        return quote;
    }

    public int getUserId() {
        return userId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public int getTotal() {
        return total;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    @Override
    public String toString() {
        String customerName = customer != null ? customer.getCompanyName() : "N/A";
        return String.format("Order[%d] - Customer: %s | Status: %s | Total: $%d", id, customerName, status, total);
    }
}
