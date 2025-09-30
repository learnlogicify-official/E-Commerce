package com.ecommerce.controller;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ProductWebController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private UserService userService;

    @GetMapping("/products")
    public String browseProducts(@RequestParam(required = false) String search,
                                @RequestParam(required = false) Long categoryId,
                                @RequestParam(required = false) String sortBy,
                                @RequestParam(required = false) String sortOrder,
                                Model model) {
        
        // Get current user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            currentUser = userService.findByUsername(auth.getName());
        }
        
        List<Product> products;
        
        // Apply filters
        if (search != null && !search.trim().isEmpty()) {
            products = productService.searchProducts(search);
        } else if (categoryId != null) {
            products = productService.getProductsByCategory(categoryId);
        } else {
            products = productService.getAllProducts();
        }
        
        // Apply sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            if ("price".equals(sortBy)) {
                if ("desc".equals(sortOrder)) {
                    products.sort((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()));
                } else {
                    products.sort((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()));
                }
            } else if ("name".equals(sortBy)) {
                if ("desc".equals(sortOrder)) {
                    products.sort((p1, p2) -> p2.getName().compareToIgnoreCase(p1.getName()));
                } else {
                    products.sort((p1, p2) -> p1.getName().compareToIgnoreCase(p2.getName()));
                }
            }
        }
        
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("search", search);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        
        return "products";
    }
    
    @GetMapping("/products/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        try {
            Product product = productService.getProductById(id);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = null;
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                currentUser = userService.findByUsername(auth.getName());
            }
            
            model.addAttribute("product", product);
            model.addAttribute("currentUser", currentUser);
            
            return "product-detail";
        } catch (RuntimeException e) {
            return "redirect:/products?error=Product not found";
        }
    }
}
