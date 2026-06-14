package xyz.lorcasdev.model;

import java.time.LocalDateTime;

import xyz.lorcasdev.util.Validator;

public class Customer {

    private int id;
    private int userId;
    private String companyName;
    private String phone;
    private String address;
    private LocalDateTime createdAt;

    public Customer() {}

    public Customer(int id) {
        this.id = id;
    }

    public Customer(String companyName, String phone, String address) {
        setCompanyName(companyName);
        setPhone(phone);
        setAddress(address);
    }

    public Customer(int id, int userId, String companyName, String phone, String address, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        setCompanyName(companyName);
        setPhone(phone);
        setAddress(address);
        this.createdAt = createdAt;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setCompanyName(String companyName) {
        Validator.notEmpty(companyName, "nombre de empresa");
        this.companyName = companyName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | User: %d", id, companyName, userId);
    }
}
