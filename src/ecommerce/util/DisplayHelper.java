package ecommerce.util;

import ecommerce.model.Order;
import ecommerce.model.Product;

/**
 * Utility class with display formatting helpers for menus and tables.
 */
public final class DisplayHelper {

    private DisplayHelper() {}

    /** Prints the main application banner. */
    public static void printBanner() {
        System.out.println("""
                
                ╔══════════════════════════════════════════════════════════════╗
                ║                                                              ║
                ║        🛒   JAVA E-COMMERCE SYSTEM  v1.0                    ║
                ║              Built with Java JDK 21 • OOP                   ║
                ║                                                              ║
                ╚══════════════════════════════════════════════════════════════╝
                """);
    }

    /** Prints the welcome / guest menu. */
    public static void printWelcomeMenu() {
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║           WELCOME  MENU              ║
                ╠══════════════════════════════════════╣
                ║  1. Register                         ║
                ║  2. Login                            ║
                ║  3. Browse Products (Guest)          ║
                ║  0. Exit                             ║
                ╚══════════════════════════════════════╝""");
    }

    /** Prints the logged-in customer menu. */
    public static void printCustomerMenu(String userName) {
        System.out.printf("""
                
                ╔══════════════════════════════════════╗
                ║   Hello, %-28s║
                ╠══════════════════════════════════════╣
                ║  1. Browse Product Catalog           ║
                ║  2. Search Products                  ║
                ║  3. Filter by Category               ║
                ║  4. Filter by Price Range            ║
                ║  5. View My Cart                     ║
                ║  6. Add Product to Cart              ║
                ║  7. Remove Item from Cart            ║
                ║  8. Update Cart Item Quantity        ║
                ║  9. Place Order                      ║
                ║ 10. My Order History                 ║
                ║ 11. Cancel an Order                  ║
                ║ 12. My Profile                       ║
                ║ 13. Change Password                  ║
                ║  0. Logout                           ║
                ╚══════════════════════════════════════╝""", userName + "  ║");
        System.out.println();
    }

    /** Prints the admin menu. */
    public static void printAdminMenu() {
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║           ADMIN  PANEL               ║
                ╠══════════════════════════════════════╣
                ║  1. Add New Product                  ║
                ║  2. View All Products                ║
                ║  3. Update Product                   ║
                ║  4. Remove Product                   ║
                ║  5. View All Orders                  ║
                ║  6. View All Users                   ║
                ║  0. Logout                           ║
                ╚══════════════════════════════════════╝""");
    }

    /** Prints all categories with numbering. */
    public static void printCategories() {
        System.out.println("\n  Product Categories:");
        Product.Category[] cats = Product.Category.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.printf("  %2d. %s%n", i + 1, cats[i]);
        }
    }

    /** Prints all payment methods with numbering. */
    public static void printPaymentMethods() {
        System.out.println("\n  Payment Methods:");
        Order.PaymentMethod[] methods = Order.PaymentMethod.values();
        for (int i = 0; i < methods.length; i++) {
            System.out.printf("  %2d. %s%n", i + 1, methods[i]);
        }
    }
}
