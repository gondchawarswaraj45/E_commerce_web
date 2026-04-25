package ecommerce.service;

import ecommerce.exception.PaymentException;
import ecommerce.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles order placement, payment simulation, and order history.
 * Demonstrates polymorphism through PaymentStrategy.
 */
public class OrderService {

    // orderId → Order
    private final Map<String, Order> ordersById = new HashMap<>();
    // userId → list of orderIds (history)
    private final Map<String, List<String>> userOrders = new HashMap<>();

    private final CartService cartService;
    private final ProductService productService;

    public OrderService(CartService cartService, ProductService productService) {
        this.cartService    = cartService;
        this.productService = productService;
    }

    /**
     * Places an order from the user's current cart.
     * Steps: validate cart → simulate payment → reduce stock → clear cart → store order.
     */
    public Order placeOrder(String userId, String shippingAddress,
                            Order.PaymentMethod paymentMethod) {

        Cart cart = cartService.getCart(userId);

        if (cart.isEmpty())
            throw new IllegalStateException("Cannot place order: cart is empty.");

        // Build OrderItem list (snapshots current prices)
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(ci -> new OrderItem(
                        ci.getProduct().getProductId(),
                        ci.getProduct().getName(),
                        ci.getProduct().getPrice(),
                        ci.getQuantity()))
                .collect(Collectors.toList());

        // Apply 5% discount for orders above ₹5000
        double total    = cart.getTotalPrice();
        double discount = total >= 5000 ? total * 0.05 : 0.0;

        // Simulate payment
        String txnId = simulatePayment(paymentMethod, total - discount);

        // Create order
        Order order = new Order(userId, orderItems, discount, shippingAddress, paymentMethod);
        order.setPaymentTransactionId(txnId);
        order.setStatus(Order.OrderStatus.CONFIRMED);

        // Reduce stock for each product
        cart.getItems().forEach(ci ->
                productService.findById(ci.getProduct().getProductId())
                        .ifPresent(p -> p.reduceStock(ci.getQuantity())));

        // Persist order
        ordersById.put(order.getOrderId(), order);
        userOrders.computeIfAbsent(userId, k -> new ArrayList<>()).add(order.getOrderId());

        // Clear cart
        cartService.clearCart(userId);

        return order;
    }

    /**
     * Simulates a payment gateway call.
     * Randomly fails ~10% of the time to demonstrate exception handling.
     */
    private String simulatePayment(Order.PaymentMethod method, double amount) {
        System.out.printf("%n  💳 Processing payment of ₹%.2f via %s...%n", amount, method);

        // Simulate processing delay
        try { Thread.sleep(1200); } catch (InterruptedException ignored) {}

        // 10% random failure simulation
        if (Math.random() < 0.10) {
            throw new PaymentException("Payment declined by gateway. Please try again.");
        }

        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        System.out.printf("  ✅ Payment successful! Transaction ID: %s%n", txnId);
        return txnId;
    }

    /**
     * Returns order history for a specific user (newest first).
     */
    public List<Order> getOrderHistory(String userId) {
        List<String> ids = userOrders.getOrDefault(userId, Collections.emptyList());
        return ids.stream()
                .map(ordersById::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Order::getOrderedAt).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Finds a specific order by ID (for admins or tracking).
     */
    public Optional<Order> findOrderById(String orderId) {
        return Optional.ofNullable(ordersById.get(orderId));
    }

    /**
     * Cancel an order if it's still in PENDING or CONFIRMED state.
     */
    public boolean cancelOrder(String userId, String orderId) {
        Order order = ordersById.get(orderId);
        if (order == null || !order.getUserId().equals(userId)) return false;

        if (order.getStatus() == Order.OrderStatus.SHIPPED ||
            order.getStatus() == Order.OrderStatus.DELIVERED) {
            System.out.println("  ❌ Cannot cancel: order is already " + order.getStatus());
            return false;
        }

        // Restore stock
        order.getItems().forEach(oi ->
                productService.findById(oi.productId())
                        .ifPresent(p -> p.increaseStock(oi.quantity())));

        order.setStatus(Order.OrderStatus.CANCELLED);
        System.out.println("  ✅ Order cancelled and stock restored.");
        return true;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(ordersById.values());
    }
}
