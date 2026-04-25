package ecommerce.service;

import ecommerce.model.Product;
import java.util.List;
import java.util.Optional;

/**
 * Interface demonstrating abstraction for product operations.
 */
public interface ProductServiceInterface {
    Product addProduct(String name, String description, double price,
                       int stock, Product.Category category, String brand);
    Optional<Product> findById(String productId);
    List<Product> getAllProducts();
    List<Product> searchByName(String keyword);
    List<Product> filterByCategory(Product.Category category);
    List<Product> filterByPriceRange(double min, double max);
    List<Product> getAvailableProducts();
    boolean updateProduct(String productId, double newPrice, int newStock);
    boolean removeProduct(String productId);
}
