package ecommerce.service;

import ecommerce.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Interface demonstrating abstraction for user operations.
 */
public interface UserServiceInterface {
    User register(String name, String email, String password, String phone, String address);
    Optional<User> login(String email, String password);
    Optional<User> findByEmail(String email);
    Optional<User> findById(String userId);
    List<User> getAllUsers();
    boolean updateProfile(String userId, String name, String phone, String address);
    boolean changePassword(String userId, String oldPassword, String newPassword);
    void logout();
    User getCurrentUser();
    boolean isLoggedIn();
}
