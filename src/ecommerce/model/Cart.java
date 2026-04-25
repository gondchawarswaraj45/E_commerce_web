package ecommerce.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Represents a user's shopping cart.
 * Each user has exactly one cart (1:1 relationship).
 */
public class Cart {

    private final String userId;
    private final List<CartItem> items;

    public Cart(String userId) {
        this.userId = userId;
        this.items  = new ArrayList<>();
    }

    public String getUserId() { return userId; }
    public List<CartItem> getItems() { return new ArrayList<>(items); }

    // Add or increment quantity if product already in cart
    public void addItem(Product product, int quantity) {
        Optional<CartItem> existing = items.stream()
                .filter(i -> i.getProduct().getProductId().equals(product.getProductId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + quantity);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    // Remove an item completely
    public boolean removeItem(String productId) {
        return items.removeIf(i -> i.getProduct().getProductId().equals(productId));
    }

    // Update quantity; returns false if item not found
    public boolean updateQuantity(String productId, int newQty) {
        Optional<CartItem> item = items.stream()
                .filter(i -> i.getProduct().getProductId().equals(productId))
                .findFirst();
        if (item.isPresent()) {
            if (newQty <= 0) {
                removeItem(productId);
            } else {
                item.get().setQuantity(newQty);
            }
            return true;
        }
        return false;
    }

    public double getTotalPrice() {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public int getTotalItems() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public boolean isEmpty() { return items.isEmpty(); }

    public void clear() { items.clear(); }

    @Override
    public String toString() {
        if (items.isEmpty()) return "  🛒  Your cart is empty!";

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                        SHOPPING CART                            ║\n");
        sb.append("╠══════════════════════════════════════════════════════════════════╣\n");
        sb.append(String.format("  %-10s | %-25s | %-10s  %-3s  %-12s%n",
                "PROD ID", "NAME", "PRICE", "QTY", "SUBTOTAL"));
        sb.append("  ─────────────────────────────────────────────────────────────────\n");
        items.forEach(i -> sb.append(i).append("\n"));
        sb.append("  ─────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  TOTAL  (%d items):  ₹%.2f%n", getTotalItems(), getTotalPrice()));
        sb.append("╚══════════════════════════════════════════════════════════════════╝\n");
        return sb.toString();
    }
}
