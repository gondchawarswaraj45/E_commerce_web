package ecommerce.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a registered user in the e-commerce system.
 * Demonstrates encapsulation with private fields and public getters/setters.
 */
public class User {

    private final String userId;
    private String name;
    private String email;
    private String passwordHash;
    private String phone;
    private String address;
    private final LocalDateTime registeredAt;
    private UserRole role;

    public enum UserRole {
        CUSTOMER, ADMIN
    }

    // Constructor for new user registration
    public User(String name, String email, String password, String phone, String address) {
        this.userId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name = name;
        this.email = email;
        this.passwordHash = hashPassword(password);
        this.phone = phone;
        this.address = address;
        this.registeredAt = LocalDateTime.now();
        this.role = UserRole.CUSTOMER;
    }

    // Simple password hashing simulation
    private String hashPassword(String password) {
        return "HASH_" + password.hashCode();
    }

    public boolean validatePassword(String password) {
        return this.passwordHash.equals(hashPassword(password));
    }

    // Getters
    public String getUserId()         { return userId; }
    public String getName()           { return name; }
    public String getEmail()          { return email; }
    public String getPhone()          { return phone; }
    public String getAddress()        { return address; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public UserRole getRole()         { return role; }

    // Setters
    public void setName(String name)       { this.name = name; }
    public void setPhone(String phone)     { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(UserRole role)     { this.role = role; }
    public void setPassword(String password) { this.passwordHash = hashPassword(password); }

    @Override
    public String toString() {
        return String.format("""
                ┌─────────────────────────────────────┐
                │           USER PROFILE              │
                ├─────────────────────────────────────┤
                │ ID      : %-26s│
                │ Name    : %-26s│
                │ Email   : %-26s│
                │ Phone   : %-26s│
                │ Role    : %-26s│
                └─────────────────────────────────────┘""",
                userId, name, email, phone, role);
    }
}
