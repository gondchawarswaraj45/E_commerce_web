package ecommerce.model;

import java.util.UUID;

/**
 * Represents a product in the catalog.
 * Uses encapsulation with validation in setters.
 */
public class Product {

    private final String productId;
    private String name;
    private String description;
    private double price;
    private int stockQuantity;
    private Category category;
    private String brand;
    private double rating;   // 0.0 – 5.0

    public enum Category {
        ELECTRONICS, CLOTHING, BOOKS, HOME_APPLIANCES, SPORTS, BEAUTY, FOOD, TOYS, OTHER
    }

    public Product(String name, String description, double price,
                   int stockQuantity, Category category, String brand) {
        this.productId     = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name          = name;
        this.description   = description;
        this.price         = price;
        this.stockQuantity = stockQuantity;
        this.category      = category;
        this.brand         = brand;
        this.rating        = 0.0;
    }

    // Getters
    public String getProductId()    { return productId; }
    public String getName()         { return name; }
    public String getDescription()  { return description; }
    public double getPrice()        { return price; }
    public int getStockQuantity()   { return stockQuantity; }
    public Category getCategory()   { return category; }
    public String getBrand()        { return brand; }
    public double getRating()       { return rating; }

    // Setters with basic validation
    public void setName(String name) {
        if (name != null && !name.isBlank()) this.name = name;
    }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) {
        if (price > 0) this.price = price;
    }
    public void setStockQuantity(int qty) {
        if (qty >= 0) this.stockQuantity = qty;
    }
    public void setCategory(Category category) { this.category = category; }
    public void setBrand(String brand)         { this.brand = brand; }
    public void setRating(double rating) {
        if (rating >= 0.0 && rating <= 5.0) this.rating = rating;
    }

    public boolean isAvailable() {
        return stockQuantity > 0;
    }

    public void reduceStock(int qty) {
        if (qty <= stockQuantity) stockQuantity -= qty;
    }

    public void increaseStock(int qty) {
        if (qty > 0) stockQuantity += qty;
    }

    @Override
    public String toString() {
        String stars = "★".repeat((int) rating) + "☆".repeat(5 - (int) rating);
        return String.format("""
                ┌──────────────────────────────────────────────────┐
                │  [%s] %-41s│
                ├──────────────────────────────────────────────────┤
                │  Brand    : %-38s│
                │  Category : %-38s│
                │  Price    : ₹%-37.2f│
                │  Stock    : %-38d│
                │  Rating   : %s                          │
                │  Desc     : %-38s│
                └──────────────────────────────────────────────────┘""",
                productId, name, brand, category, price, stockQuantity, stars, description);
    }
}
