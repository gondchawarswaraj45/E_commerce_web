package ecommerce.service;

import ecommerce.exception.ProductNotFoundException;
import ecommerce.model.Product;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implements ProductServiceInterface.
 * Manages product catalog using HashMap for O(1) lookup by productId.
 * Uses Streams API for all search/filter operations.
 */
public class ProductService implements ProductServiceInterface {

    private final Map<String, Product> productsById = new HashMap<>();

    @Override
    public Product addProduct(String name, String description, double price,
                              int stock, Product.Category category, String brand) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Product name is required.");
        if (price <= 0)  throw new IllegalArgumentException("Price must be positive.");
        if (stock < 0)   throw new IllegalArgumentException("Stock cannot be negative.");

        Product product = new Product(name, description, price, stock, category, brand);
        productsById.put(product.getProductId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(String productId) {
        return Optional.ofNullable(productsById.get(productId));
    }

    @Override
    public List<Product> getAllProducts() {
        return new ArrayList<>(productsById.values());
    }

    @Override
    public List<Product> searchByName(String keyword) {
        String kw = keyword.toLowerCase();
        return productsById.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(kw)
                          || p.getBrand().toLowerCase().contains(kw)
                          || p.getDescription().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> filterByCategory(Product.Category category) {
        return productsById.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> filterByPriceRange(double min, double max) {
        return productsById.values().stream()
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> getAvailableProducts() {
        return productsById.values().stream()
                .filter(Product::isAvailable)
                .collect(Collectors.toList());
    }

    @Override
    public boolean updateProduct(String productId, double newPrice, int newStock) {
        Product p = productsById.get(productId);
        if (p == null) return false;
        if (newPrice > 0)  p.setPrice(newPrice);
        if (newStock >= 0) p.setStockQuantity(newStock);
        return true;
    }

    @Override
    public boolean removeProduct(String productId) {
        return productsById.remove(productId) != null;
    }

    /**
     * Seeds the catalog with sample products for testing.
     */
    public void seedProducts() {
        addProduct("Samsung Galaxy S24",  "Latest Android flagship",       79999, 50, Product.Category.ELECTRONICS,     "Samsung");
        addProduct("iPhone 15",           "Apple flagship smartphone",      89999, 30, Product.Category.ELECTRONICS,     "Apple");
        addProduct("Levi's Jeans 511",    "Slim fit stretchable denim",      3499,100, Product.Category.CLOTHING,         "Levi's");
        addProduct("Nike Air Max 270",    "Comfortable running shoes",       8999, 75, Product.Category.SPORTS,           "Nike");
        addProduct("The Alchemist",       "Best-selling novel by Coelho",     399,200, Product.Category.BOOKS,            "HarperCollins");
        addProduct("Sony WH-1000XM5",    "Noise cancelling headphones",    29999, 40, Product.Category.ELECTRONICS,     "Sony");
        addProduct("Instant Pot Duo 7",  "7-in-1 Electric Pressure Cooker",  6999, 60, Product.Category.HOME_APPLIANCES, "Instant Pot");
        addProduct("Lakme Face Serum",   "Vitamin C brightening serum",     1299, 90, Product.Category.BEAUTY,          "Lakme");
        addProduct("LEGO Creator Set",   "3-in-1 creative building kit",    4999, 35, Product.Category.TOYS,            "LEGO");
        addProduct("Quaker Oats 2kg",    "Heart healthy whole grain oats",   599,120, Product.Category.FOOD,            "Quaker");

        System.out.println("  [SEED] 10 sample products added to catalog.");
    }
}
