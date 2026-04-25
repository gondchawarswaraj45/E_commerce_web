package ecommerce.exception;

/**
 * Thrown when a user tries to perform an action without being authenticated.
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
