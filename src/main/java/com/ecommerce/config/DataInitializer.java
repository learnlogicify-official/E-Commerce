package com.ecommerce.config;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public void run(String... args) throws Exception {
        initializeUsers();
        initializeCategories();
        initializeProducts();
    }
    
    private void initializeUsers() {
        if (userRepository.count() == 0) {
            List<User> users = Arrays.asList(
                new User("admin", "admin@ecommerce.com", "admin123", "Admin", "User"),
                new User("john_doe", "john@example.com", "password123", "John", "Doe"),
                new User("jane_smith", "jane@example.com", "password123", "Jane", "Smith"),
                new User("bob_wilson", "bob@example.com", "password123", "Bob", "Wilson")
            );
            
            users.get(0).setRole(User.Role.ADMIN);
            
            userRepository.saveAll(users);
            System.out.println("Initialized " + users.size() + " users");
        }
    }
    
    private void initializeCategories() {
        if (categoryRepository.count() == 0) {
            List<Category> categories = Arrays.asList(
                new Category("Electronics", "Electronic devices and gadgets"),
                new Category("Clothing", "Fashion and apparel"),
                new Category("Books", "Books and educational materials"),
                new Category("Home & Garden", "Home improvement and garden supplies"),
                new Category("Sports", "Sports equipment and accessories"),
                new Category("Beauty", "Beauty and personal care products")
            );
            
            categoryRepository.saveAll(categories);
            System.out.println("Initialized " + categories.size() + " categories");
        }
    }
    
    private void initializeProducts() {
        if (productRepository.count() == 0) {
            List<Category> categories = categoryRepository.findAll();
            
            List<Product> products = Arrays.asList(
                // Electronics
                new Product("iPhone 15", "Latest Apple iPhone with advanced features", 
                    new BigDecimal("999.99"), 50, categories.get(0)),
                new Product("Samsung Galaxy S24", "Premium Android smartphone", 
                    new BigDecimal("899.99"), 30, categories.get(0)),
                new Product("MacBook Pro", "Professional laptop for developers", 
                    new BigDecimal("1999.99"), 20, categories.get(0)),
                new Product("AirPods Pro", "Wireless earbuds with noise cancellation", 
                    new BigDecimal("249.99"), 100, categories.get(0)),
                
                // Clothing
                new Product("Nike Air Max", "Comfortable running shoes", 
                    new BigDecimal("129.99"), 75, categories.get(1)),
                new Product("Levi's Jeans", "Classic denim jeans", 
                    new BigDecimal("79.99"), 60, categories.get(1)),
                new Product("Adidas T-Shirt", "Comfortable cotton t-shirt", 
                    new BigDecimal("29.99"), 120, categories.get(1)),
                
                // Books
                new Product("Clean Code", "A Handbook of Agile Software Craftsmanship", 
                    new BigDecimal("39.99"), 25, categories.get(2)),
                new Product("Design Patterns", "Elements of Reusable Object-Oriented Software", 
                    new BigDecimal("49.99"), 15, categories.get(2)),
                new Product("Spring Boot in Action", "Comprehensive guide to Spring Boot", 
                    new BigDecimal("44.99"), 20, categories.get(2)),
                
                // Home & Garden
                new Product("Coffee Maker", "Automatic drip coffee maker", 
                    new BigDecimal("89.99"), 40, categories.get(3)),
                new Product("Garden Hose", "50ft expandable garden hose", 
                    new BigDecimal("34.99"), 30, categories.get(3)),
                
                // Sports
                new Product("Yoga Mat", "Non-slip yoga mat", 
                    new BigDecimal("24.99"), 50, categories.get(4)),
                new Product("Dumbbells Set", "Adjustable dumbbells 5-50 lbs", 
                    new BigDecimal("199.99"), 15, categories.get(4)),
                
                // Beauty
                new Product("Moisturizer", "Hydrating face moisturizer", 
                    new BigDecimal("19.99"), 80, categories.get(5)),
                new Product("Shampoo", "Natural ingredients shampoo", 
                    new BigDecimal("14.99"), 100, categories.get(5))
            );
            
            // Set SKUs for products
            for (int i = 0; i < products.size(); i++) {
                products.get(i).setSku("SKU-" + String.format("%03d", i + 1));
            }
            
            productRepository.saveAll(products);
            System.out.println("Initialized " + products.size() + " products");
        }
    }
}


