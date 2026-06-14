package xyz.lorcasdev.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import xyz.lorcasdev.util.Validator;

public class OrderItemSlot {

    private int id;
    private OrderItem orderItem;
    private LocalDate slotDate;
    private double assignedHours;
    private double completedHours;
    private LocalDateTime completedAt;
    private int completedBy;

    public OrderItemSlot() {}

    public OrderItemSlot(int id) {
        this.id = id;
    }

    public OrderItemSlot(OrderItem orderItem, LocalDate slotDate, double assignedHours) {
        this.orderItem = orderItem;
        this.slotDate = slotDate;
        this.assignedHours = assignedHours;
    }

    public OrderItemSlot(int id, OrderItem orderItem, LocalDate slotDate, double assignedHours) {
        this.id = id;
        this.orderItem = orderItem;
        this.slotDate = slotDate;
        this.assignedHours = assignedHours;
    }

    public OrderItemSlot(int id, OrderItem orderItem, LocalDate slotDate, double assignedHours, double completedHours, LocalDateTime completedAt, int completedBy) {
        this.id = id;
        this.orderItem = orderItem;
        this.slotDate = slotDate;
        this.assignedHours = assignedHours;
        this.completedHours = completedHours;
        this.completedAt = completedAt;
        this.completedBy = completedBy;
    }

    public void setId(int id) { this.id = id; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }
    public void setSlotDate(LocalDate slotDate) { this.slotDate = slotDate; }
    public void setAssignedHours(double assignedHours) { Validator.notNegative(assignedHours, "assigned_hours"); this.assignedHours = assignedHours; }
    public void setCompletedHours(double completedHours) { Validator.notNegative(completedHours, "completed_hours"); this.completedHours = completedHours; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public void setCompletedBy(int completedBy) { this.completedBy = completedBy; }

    public int getId() { return id; }
    public OrderItem getOrderItem() { return orderItem; }
    public LocalDate getSlotDate() { return slotDate; }
    public double getAssignedHours() { return assignedHours; }
    public double getCompletedHours() { return completedHours; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public int getCompletedBy() { return completedBy; }

    @Override
    public String toString() {
        return String.format("OrderItemSlot[%d] - OrderItem: %d | Date: %s | Hours: %.1f/%.1f", id, orderItem.getId(), slotDate, completedHours, assignedHours);
    }
}
