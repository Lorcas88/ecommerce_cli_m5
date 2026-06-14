package xyz.lorcasdev.model;

import java.time.LocalDateTime;

import xyz.lorcasdev.model.enums.Role;
import xyz.lorcasdev.util.Validator;

public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private Role role;
    private boolean isActive;
    private LocalDateTime createdAt;

    public User() {}

    public User(int id) {
        this.id = id;
    }

    public User(String username, String passwordHash, String email, String fullName, Role role) {
        setUsername(username);
        setPasswordHash(passwordHash);
        setEmail(email);
        setFullName(fullName);
        setRole(role);
    }

    public User(int id, String username, String passwordHash, String email, String fullName, Role role, boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        setUsername(username);
        setPasswordHash(passwordHash);
        setEmail(email);
        setFullName(fullName);
        setRole(role);
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public void setUsername(String username) {
        Validator.notEmpty(username, "nombre de usuario");
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        Validator.notEmpty(passwordHash, "contraseña");
        this.passwordHash = passwordHash;
    }

    public void setEmail(String email) {
        Validator.notEmpty(email, "email");
        this.email = email;
    }

    public void setFullName(String fullName) {
        Validator.notEmpty(fullName, "nombre completo");
        this.fullName = fullName;
    }

    public void setRole(Role role) {
        Validator.notNull(role, "rol");
        this.role = role;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public boolean isActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("User[%d] %s (%s) - %s", id, username, fullName, role);
    }
}
