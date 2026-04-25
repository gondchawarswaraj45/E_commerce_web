package ecommerce.model;

/**
 * Represents a single item in the shopping cart.
 * Uses Java record-like immutability pattern with controlled mutation.
 */
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        this.product  = product;
        this.quantity = quantity;
    }

    public Product getProduct()  { return product; }
    public int getQuantity()     { return quantity; }

    public void setQuantity(int quantity) {
        if (quantity > 0) this.quantity = quantity;
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("  %-10s | %-25s | ₹%8.2f x %2d = ₹%10.2f",
                product.getProductId(), product.getName(),
                product.getPrice(), quantity, getSubtotal());
    }
}
