package ecommerce.service;

import ecommerce.exception.InsufficientStockException;
import ecommerce.exception.ProductNotFoundException;
import ecommerce.model.Cart;
import ecommerce.model.Product;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Manages shopping carts for all users.
 * One cart per user – identified by userId.
 */
public class CartService {

    // userId → Cart
    private final Map<String, Cart> carts = new HashMap<>();
    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    /** Returns (or lazily creates) the cart for the given user. */
    public Cart getCart(String userId) {
        return carts.computeIfAbsent(userId, Cart::new);
    }

    /**
     * Adds a product to the user's cart after validating stock.
     */
    public void addToCart(String userId, String productId, int quantity) {
        Product product = productService.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (!product.isAvailable())
            throw new InsufficientStockException(product.getName(), quantity, 0);

        if (quantity > product.getStockQuantity())
            throw new InsufficientStockException(product.getName(), quantity, product.getStockQuantity());

        getCart(userId).addItem(product, quantity);
        System.out.printf("  ✅ Added %d × '%s' to cart.%n", quantity, product.getName());
    }

    /**
     * Removes an item from the user's cart.
     */
    public boolean removeFromCart(String userId, String productId) {
        Cart cart = getCart(userId);
        boolean removed = cart.removeItem(productId);
        if (removed) System.out.println("  ✅ Item removed from cart.");
        else         System.out.println("  ⚠️  Item not found in cart.");
        return removed;
    }

    /**
     * Updates the quantity of an item already in the cart.
     */
    public boolean updateCartItem(String userId, String productId, int newQty) {
        // Validate against current stock
        if (newQty > 0) {
            Product product = productService.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
            if (newQty > product.getStockQuantity())
                throw new InsufficientStockException(product.getName(), newQty, product.getStockQuantity());
        }
        boolean updated = getCart(userId).updateQuantity(productId, newQty);
        if (updated) System.out.println("  ✅ Cart updated.");
        else         System.out.println("  ⚠️  Item not found in cart.");
        return updated;
    }

    /**
     * Clears all items from the user's cart.
     */
    public void clearCart(String userId) {
        getCart(userId).clear();
    }

    public void displayCart(String userId) {
        System.out.println(getCart(userId));
    }
}
