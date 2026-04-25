package ecommerce.main;

import ecommerce.exception.*;
import ecommerce.model.*;
import ecommerce.service.*;
import ecommerce.util.*;

import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║           Java E-Commerce System  –  Entry Point                ║
 * ║           JDK 21 | OOP | Streams | Records | Switch Expr.       ║
 * ╚══════════════════════════════════════════════════════════════════╝
 *
 * Wires all services together and drives the menu-based console UI.
 */
public class MainApp {

    // ─── Service Layer ────────────────────────────────────────────────────────
    private static final UserService    userService    = new UserService();
    private static final ProductService productService = new ProductService();
    private static final CartService    cartService    = new CartService(productService);
    private static final OrderService   orderService   = new OrderService(cartService, productService);

    public static void main(String[] args) {

        DisplayHelper.printBanner();
        System.out.println("  Initialising system...");
        userService.seedAdmin();
        productService.seedProducts();
        System.out.println();

        boolean running = true;

        while (running) {
            if (!userService.isLoggedIn()) {
                running = handleWelcomeMenu();
            } else {
                User current = userService.getCurrentUser();
                // Java 21 switch expression to choose menu
                running = switch (current.getRole()) {
                    case ADMIN    -> handleAdminMenu();
                    case CUSTOMER -> handleCustomerMenu();
                };
            }
        }

        System.out.println("\n  👋  Thank you for shopping with us! Goodbye.\n");
        ConsoleHelper.close();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  WELCOME / GUEST MENU
    // ═══════════════════════════════════════════════════════════════════════════

    private static boolean handleWelcomeMenu() {
        DisplayHelper.printWelcomeMenu();
        int choice = ConsoleHelper.readIntInRange("  Enter choice: ", 0, 3);

        return switch (choice) {
            case 1 -> { doRegister();         yield true; }
            case 2 -> { doLogin();            yield true; }
            case 3 -> { doBrowseProducts();   yield true; }
            case 0 -> false;
            default -> true;
        };
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CUSTOMER MENU
    // ═══════════════════════════════════════════════════════════════════════════

    private static boolean handleCustomerMenu() {
        User user = userService.getCurrentUser();
        DisplayHelper.printCustomerMenu(user.getName());
        int choice = ConsoleHelper.readIntInRange("  Enter choice: ", 0, 13);

        return switch (choice) {
            case 1  -> { doBrowseProducts();                    yield true; }
            case 2  -> { doSearchProducts();                    yield true; }
            case 3  -> { doFilterByCategory();                  yield true; }
            case 4  -> { doFilterByPrice();                     yield true; }
            case 5  -> { cartService.displayCart(user.getUserId()); ConsoleHelper.pressEnterToContinue(); yield true; }
            case 6  -> { doAddToCart(user.getUserId());         yield true; }
            case 7  -> { doRemoveFromCart(user.getUserId());    yield true; }
            case 8  -> { doUpdateCart(user.getUserId());        yield true; }
            case 9  -> { doPlaceOrder(user);                    yield true; }
            case 10 -> { doOrderHistory(user.getUserId());      yield true; }
            case 11 -> { doCancelOrder(user);                   yield true; }
            case 12 -> { System.out.println(user); ConsoleHelper.pressEnterToContinue(); yield true; }
            case 13 -> { doChangePassword(user);                yield true; }
            case 0  -> { userService.logout(); ConsoleHelper.printSuccess("Logged out."); yield true; }
            default -> true;
        };
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN MENU
    // ═══════════════════════════════════════════════════════════════════════════

    private static boolean handleAdminMenu() {
        DisplayHelper.printAdminMenu();
        int choice = ConsoleHelper.readIntInRange("  Enter choice: ", 0, 6);

        return switch (choice) {
            case 1 -> { doAdminAddProduct();    yield true; }
            case 2 -> { doBrowseProducts();     yield true; }
            case 3 -> { doAdminUpdateProduct(); yield true; }
            case 4 -> { doAdminRemoveProduct(); yield true; }
            case 5 -> { doAdminViewOrders();    yield true; }
            case 6 -> { doAdminViewUsers();     yield true; }
            case 0 -> { userService.logout(); ConsoleHelper.printSuccess("Admin logged out."); yield true; }
            default -> true;
        };
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  AUTHENTICATION HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static void doRegister() {
        ConsoleHelper.printHeader("NEW USER REGISTRATION");
        try {
            String name    = ConsoleHelper.readNonBlank("  Full Name    : ");
            String email   = ConsoleHelper.readNonBlank("  Email        : ");
            String pass    = ConsoleHelper.readNonBlank("  Password (6+ chars): ");
            String phone   = ConsoleHelper.readNonBlank("  Phone Number : ");
            String address = ConsoleHelper.readNonBlank("  Address      : ");

            User user = userService.register(name, email, pass, phone, address);
            ConsoleHelper.printSuccess("Registration successful! Your User ID: " + user.getUserId());
            System.out.println(user);
        } catch (IllegalArgumentException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doLogin() {
        ConsoleHelper.printHeader("USER LOGIN");
        try {
            String email = ConsoleHelper.readNonBlank("  Email   : ");
            String pass  = ConsoleHelper.readNonBlank("  Password: ");

            userService.login(email, pass).ifPresentOrElse(
                user -> {
                    ConsoleHelper.printSuccess("Welcome back, " + user.getName() + "! [" + user.getRole() + "]");
                },
                () -> ConsoleHelper.printError("Invalid email or password.")
            );
        } catch (Exception e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doChangePassword(User user) {
        ConsoleHelper.printHeader("CHANGE PASSWORD");
        try {
            String old    = ConsoleHelper.readNonBlank("  Current Password   : ");
            String newPwd = ConsoleHelper.readNonBlank("  New Password (6+)  : ");
            String confirm= ConsoleHelper.readNonBlank("  Confirm Password   : ");

            if (!newPwd.equals(confirm)) {
                ConsoleHelper.printError("Passwords do not match.");
                ConsoleHelper.pressEnterToContinue();
                return;
            }
            if (userService.changePassword(user.getUserId(), old, newPwd)) {
                ConsoleHelper.printSuccess("Password changed successfully.");
            } else {
                ConsoleHelper.printError("Current password is incorrect.");
            }
        } catch (IllegalArgumentException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRODUCT HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static void doBrowseProducts() {
        ConsoleHelper.printHeader("PRODUCT CATALOG");
        List<Product> products = productService.getAvailableProducts();
        if (products.isEmpty()) {
            ConsoleHelper.printInfo("No products available.");
        } else {
            System.out.printf("  Found %d product(s):%n%n", products.size());
            products.forEach(System.out::println);
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doSearchProducts() {
        ConsoleHelper.printHeader("SEARCH PRODUCTS");
        String keyword = ConsoleHelper.readNonBlank("  Enter keyword (name/brand/description): ");
        List<Product> results = productService.searchByName(keyword);
        if (results.isEmpty()) {
            ConsoleHelper.printInfo("No products found for: " + keyword);
        } else {
            System.out.printf("  Found %d result(s):%n%n", results.size());
            results.forEach(System.out::println);
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doFilterByCategory() {
        ConsoleHelper.printHeader("FILTER BY CATEGORY");
        DisplayHelper.printCategories();
        Product.Category[] cats = Product.Category.values();
        int idx = ConsoleHelper.readIntInRange("  Select category (1-" + cats.length + "): ", 1, cats.length);
        Product.Category chosen = cats[idx - 1];

        List<Product> results = productService.filterByCategory(chosen);
        System.out.printf("%n  Products in [%s]: %d found%n%n", chosen, results.size());
        results.forEach(System.out::println);
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doFilterByPrice() {
        ConsoleHelper.printHeader("FILTER BY PRICE RANGE");
        double min = ConsoleHelper.readDouble("  Minimum price (₹): ");
        double max = ConsoleHelper.readDouble("  Maximum price (₹): ");

        if (min > max) {
            ConsoleHelper.printError("Min price cannot exceed max price.");
            ConsoleHelper.pressEnterToContinue();
            return;
        }

        List<Product> results = productService.filterByPriceRange(min, max);
        System.out.printf("%n  Products between ₹%.2f – ₹%.2f: %d found%n%n", min, max, results.size());
        results.forEach(System.out::println);
        ConsoleHelper.pressEnterToContinue();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CART HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static void doAddToCart(String userId) {
        ConsoleHelper.printHeader("ADD TO CART");
        try {
            String productId = ConsoleHelper.readNonBlank("  Product ID: ").toUpperCase();
            int qty = ConsoleHelper.readIntInRange("  Quantity  : ", 1, 100);
            cartService.addToCart(userId, productId, qty);
        } catch (ProductNotFoundException | InsufficientStockException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doRemoveFromCart(String userId) {
        ConsoleHelper.printHeader("REMOVE FROM CART");
        cartService.displayCart(userId);
        String productId = ConsoleHelper.readNonBlank("  Product ID to remove: ").toUpperCase();
        cartService.removeFromCart(userId, productId);
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doUpdateCart(String userId) {
        ConsoleHelper.printHeader("UPDATE CART QUANTITY");
        cartService.displayCart(userId);
        try {
            String productId = ConsoleHelper.readNonBlank("  Product ID: ").toUpperCase();
            int newQty = ConsoleHelper.readInt("  New Quantity (0 = remove): ");
            cartService.updateCartItem(userId, productId, newQty);
        } catch (ProductNotFoundException | InsufficientStockException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ORDER HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static void doPlaceOrder(User user) {
        ConsoleHelper.printHeader("PLACE ORDER");

        // Show cart summary first
        Cart cart = cartService.getCart(user.getUserId());
        if (cart.isEmpty()) {
            ConsoleHelper.printError("Your cart is empty. Add products first.");
            ConsoleHelper.pressEnterToContinue();
            return;
        }
        cartService.displayCart(user.getUserId());

        // Confirm before proceeding
        if (!ConsoleHelper.readYesNo("  Proceed to checkout?")) {
            ConsoleHelper.pressEnterToContinue();
            return;
        }

        // Shipping address
        String address = ConsoleHelper.readNonBlank("  Shipping Address (or press Enter to use profile address): ");
        if (address.isBlank()) address = user.getAddress();

        // Payment method
        DisplayHelper.printPaymentMethods();
        Order.PaymentMethod[] methods = Order.PaymentMethod.values();
        int pmIdx = ConsoleHelper.readIntInRange("  Select payment method (1-" + methods.length + "): ", 1, methods.length);
        Order.PaymentMethod paymentMethod = methods[pmIdx - 1];

        try {
            Order order = orderService.placeOrder(user.getUserId(), address, paymentMethod);
            System.out.println(order);
            ConsoleHelper.printSuccess("🎉 Order placed successfully!");
            if (order.getDiscountAmount() > 0) {
                ConsoleHelper.printInfo(String.format("You saved ₹%.2f with our discount!", order.getDiscountAmount()));
            }
        } catch (PaymentException e) {
            ConsoleHelper.printError("Payment Failed: " + e.getMessage());
        } catch (IllegalStateException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doOrderHistory(String userId) {
        ConsoleHelper.printHeader("MY ORDER HISTORY");
        List<Order> orders = orderService.getOrderHistory(userId);
        if (orders.isEmpty()) {
            ConsoleHelper.printInfo("No orders placed yet.");
        } else {
            System.out.printf("  You have %d order(s):%n", orders.size());
            orders.forEach(System.out::println);
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doCancelOrder(User user) {
        ConsoleHelper.printHeader("CANCEL ORDER");
        List<Order> orders = orderService.getOrderHistory(user.getUserId());
        if (orders.isEmpty()) {
            ConsoleHelper.printInfo("No orders to cancel.");
            ConsoleHelper.pressEnterToContinue();
            return;
        }
        // Show summary of active orders
        orders.stream()
              .filter(o -> o.getStatus() != Order.OrderStatus.DELIVERED &&
                           o.getStatus() != Order.OrderStatus.CANCELLED)
              .forEach(o -> System.out.printf("  [%s]  Status: %-15s  Amount: ₹%.2f%n",
                      o.getOrderId(), o.getStatus(), o.getFinalAmount()));

        String orderId = ConsoleHelper.readNonBlank("  Enter Order ID to cancel: ").toUpperCase();
        orderService.cancelOrder(user.getUserId(), orderId);
        ConsoleHelper.pressEnterToContinue();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ADMIN HANDLERS
    // ═══════════════════════════════════════════════════════════════════════════

    private static void doAdminAddProduct() {
        ConsoleHelper.printHeader("ADD NEW PRODUCT");
        try {
            String name   = ConsoleHelper.readNonBlank("  Product Name   : ");
            String desc   = ConsoleHelper.readNonBlank("  Description    : ");
            double price  = ConsoleHelper.readDouble("  Price (₹)      : ");
            int stock     = ConsoleHelper.readInt("  Stock Quantity : ");
            String brand  = ConsoleHelper.readNonBlank("  Brand          : ");
            DisplayHelper.printCategories();
            Product.Category[] cats = Product.Category.values();
            int idx = ConsoleHelper.readIntInRange("  Select Category: ", 1, cats.length);

            Product p = productService.addProduct(name, desc, price, stock, cats[idx - 1], brand);
            ConsoleHelper.printSuccess("Product added! ID: " + p.getProductId());
            System.out.println(p);
        } catch (IllegalArgumentException e) {
            ConsoleHelper.printError(e.getMessage());
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doAdminUpdateProduct() {
        ConsoleHelper.printHeader("UPDATE PRODUCT");
        String productId = ConsoleHelper.readNonBlank("  Product ID: ").toUpperCase();
        productService.findById(productId).ifPresentOrElse(p -> {
            System.out.println(p);
            double newPrice = ConsoleHelper.readDouble("  New Price (0 = no change): ");
            int newStock    = ConsoleHelper.readInt("  New Stock (-1 = no change): ");
            productService.updateProduct(productId,
                    newPrice > 0 ? newPrice : p.getPrice(),
                    newStock >= 0 ? newStock : p.getStockQuantity());
            ConsoleHelper.printSuccess("Product updated.");
        }, () -> ConsoleHelper.printError("Product not found: " + productId));
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doAdminRemoveProduct() {
        ConsoleHelper.printHeader("REMOVE PRODUCT");
        String productId = ConsoleHelper.readNonBlank("  Product ID: ").toUpperCase();
        if (productService.removeProduct(productId)) {
            ConsoleHelper.printSuccess("Product removed.");
        } else {
            ConsoleHelper.printError("Product not found: " + productId);
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doAdminViewOrders() {
        ConsoleHelper.printHeader("ALL ORDERS");
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            ConsoleHelper.printInfo("No orders in system.");
        } else {
            System.out.printf("  Total orders: %d%n", orders.size());
            orders.forEach(System.out::println);
        }
        ConsoleHelper.pressEnterToContinue();
    }

    private static void doAdminViewUsers() {
        ConsoleHelper.printHeader("ALL REGISTERED USERS");
        List<User> users = userService.getAllUsers();
        System.out.printf("  Total users: %d%n%n", users.size());
        users.forEach(u -> System.out.printf("  [%s]  %-20s  %-30s  %s%n",
                u.getUserId(), u.getName(), u.getEmail(), u.getRole()));
        ConsoleHelper.pressEnterToContinue();
    }
}
