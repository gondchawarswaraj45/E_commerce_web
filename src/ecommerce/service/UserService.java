package ecommerce.service;

import ecommerce.exception.AuthenticationException;
import ecommerce.model.User;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implements UserServiceInterface.
 * Manages user registration, login, session, and profile operations.
 * Uses HashMap for O(1) lookups by userId and email.
 */
public class UserService implements UserServiceInterface {

    // Primary store: userId → User
    private final Map<String, User> usersById   = new HashMap<>();
    // Secondary index: email → userId (for fast login)
    private final Map<String, String> emailIndex = new HashMap<>();

    // Session management
    private User currentUser = null;

    @Override
    public User register(String name, String email, String password,
                         String phone, String address) {
        // Validation
        if (name == null || name.isBlank())     throw new IllegalArgumentException("Name is required.");
        if (email == null || email.isBlank())   throw new IllegalArgumentException("Email is required.");
        if (!email.contains("@"))              throw new IllegalArgumentException("Invalid email format.");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (phone == null || phone.isBlank())   throw new IllegalArgumentException("Phone is required.");

        if (emailIndex.containsKey(email.toLowerCase()))
            throw new IllegalArgumentException("Email already registered: " + email);

        User user = new User(name, email.toLowerCase(), password, phone, address);
        usersById.put(user.getUserId(), user);
        emailIndex.put(email.toLowerCase(), user.getUserId());
        return user;
    }

    @Override
    public Optional<User> login(String email, String password) {
        String uid = emailIndex.get(email.toLowerCase());
        if (uid == null) return Optional.empty();

        User user = usersById.get(uid);
        if (user != null && user.validatePassword(password)) {
            this.currentUser = user;
            return Optional.of(user);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String uid = emailIndex.get(email.toLowerCase());
        return uid != null ? Optional.ofNullable(usersById.get(uid)) : Optional.empty();
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(usersById.values());
    }

    @Override
    public boolean updateProfile(String userId, String name, String phone, String address) {
        User user = usersById.get(userId);
        if (user == null) return false;
        if (name != null && !name.isBlank()) user.setName(name);
        if (phone != null && !phone.isBlank()) user.setPhone(phone);
        if (address != null && !address.isBlank()) user.setAddress(address);
        return true;
    }

    @Override
    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        User user = usersById.get(userId);
        if (user == null) return false;
        if (!user.validatePassword(oldPassword)) return false;
        if (newPassword.length() < 6)
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        user.setPassword(newPassword);
        return true;
    }

    @Override
    public void logout() {
        this.currentUser = null;
    }

    @Override
    public User getCurrentUser() {
        if (currentUser == null)
            throw new AuthenticationException("No user is currently logged in.");
        return currentUser;
    }

    @Override
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /** Seed the service with a default admin account. */
    public void seedAdmin() {
        User admin = register("Admin", "admin@shop.com", "admin123",
                "9999999999", "Head Office, Mumbai");
        admin.setRole(User.UserRole.ADMIN);
        System.out.println("  [SEED] Admin account created → admin@shop.com / admin123");
    }
}
