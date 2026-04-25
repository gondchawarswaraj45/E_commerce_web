package ecommerce.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents a placed order. Immutable after creation except for status changes.
 * Demonstrates abstraction and encapsulation.
 */
public class Order {

    public enum OrderStatus {
        PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }

    public enum PaymentMethod {
        CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, CASH_ON_DELIVERY, WALLET
    }

    private final String orderId;
    private final String userId;
    private final List<OrderItem> items;
    private final double totalAmount;
    private final double discountAmount;
    private final double finalAmount;
    private final String shippingAddress;
    private final PaymentMethod paymentMethod;
    private final LocalDateTime orderedAt;
    private OrderStatus status;
    private String paymentTransactionId;

    public Order(String userId, List<OrderItem> items, double discountAmount,
                 String shippingAddress, PaymentMethod paymentMethod) {
        this.orderId           = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.userId            = userId;
        this.items             = Collections.unmodifiableList(items);
        this.totalAmount       = items.stream().mapToDouble(OrderItem::subtotal).sum();
        this.discountAmount    = discountAmount;
        this.finalAmount       = totalAmount - discountAmount;
        this.shippingAddress   = shippingAddress;
        this.paymentMethod     = paymentMethod;
        this.orderedAt         = LocalDateTime.now();
        this.status            = OrderStatus.PENDING;
        this.paymentTransactionId = "";
    }

    // Getters
    public String getOrderId()               { return orderId; }
    public String getUserId()                { return userId; }
    public List<OrderItem> getItems()        { return items; }
    public double getTotalAmount()           { return totalAmount; }
    public double getDiscountAmount()        { return discountAmount; }
    public double getFinalAmount()           { return finalAmount; }
    public String getShippingAddress()       { return shippingAddress; }
    public PaymentMethod getPaymentMethod()  { return paymentMethod; }
    public LocalDateTime getOrderedAt()      { return orderedAt; }
    public OrderStatus getStatus()           { return status; }
    public String getPaymentTransactionId()  { return paymentTransactionId; }

    // Only status and transaction ID may be updated post-creation
    public void setStatus(OrderStatus status)                       { this.status = status; }
    public void setPaymentTransactionId(String txnId)              { this.paymentTransactionId = txnId; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════════════╗\n");
        sb.append(String.format("║  ORDER ID : %-52s║%n", orderId));
        sb.append(String.format("║  Date     : %-52s║%n", orderedAt.format(fmt)));
        sb.append(String.format("║  Status   : %-52s║%n", status));
        sb.append(String.format("║  Payment  : %-52s║%n", paymentMethod));
        sb.append(String.format("║  TXN ID   : %-52s║%n",
                paymentTransactionId.isEmpty() ? "N/A" : paymentTransactionId));
        sb.append("╠══════════════════════════════════════════════════════════════════╣\n");
        sb.append(String.format("  %-10s | %-25s | %-10s  %-3s  %-12s%n",
                "PROD ID", "NAME", "PRICE", "QTY", "SUBTOTAL"));
        sb.append("  ─────────────────────────────────────────────────────────────────\n");
        items.forEach(i -> sb.append(i).append("\n"));
        sb.append("  ─────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  Subtotal     : ₹%.2f%n", totalAmount));
        sb.append(String.format("  Discount     : -₹%.2f%n", discountAmount));
        sb.append(String.format("  TOTAL PAID   : ₹%.2f%n", finalAmount));
        sb.append(String.format("  Address      : %s%n", shippingAddress));
        sb.append("╚══════════════════════════════════════════════════════════════════╝\n");
        return sb.toString();
    }
}
