package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    public Cart getOrCreateCart(Long userId) {
        Optional<Cart> cartOpt = cartRepository.findByUserId(userId);
        if (cartOpt.isPresent()) {
            return cartOpt.get();
        }
        
        // Create new cart for user
        User user = new User();
        user.setId(userId);
        Cart cart = new Cart(user);
        return cartRepository.save(cart);
    }
    
    public Cart addItemToCart(Long userId, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        if (!product.getIsActive()) {
            throw new RuntimeException("Product is not available");
        }
        
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
        }
        
        Optional<CartItem> existingItem = cartItemRepository.findByCartAndProduct(cart, product);
        
        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + quantity;
            
            if (product.getStockQuantity() < newQuantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
            }
            
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        } else {
            CartItem cartItem = new CartItem(cart, product, quantity);
            cartItemRepository.save(cartItem);
        }
        
        updateCartTotal(cart);
        return cart;
    }
    
    public Cart updateCartItemQuantity(Long userId, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        Optional<CartItem> cartItemOpt = cartItemRepository.findByCartAndProduct(cart, product);
        
        if (cartItemOpt.isPresent()) {
            CartItem cartItem = cartItemOpt.get();
            
            if (quantity <= 0) {
                cartItemRepository.delete(cartItem);
            } else {
                if (product.getStockQuantity() < quantity) {
                    throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
                }
                cartItem.setQuantity(quantity);
                cartItemRepository.save(cartItem);
            }
        } else if (quantity > 0) {
            if (product.getStockQuantity() < quantity) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity());
            }
            CartItem cartItem = new CartItem(cart, product, quantity);
            cartItemRepository.save(cartItem);
        }
        
        updateCartTotal(cart);
        return cart;
    }
    
    public Cart removeItemFromCart(Long userId, Long productId) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
        
        Optional<CartItem> cartItemOpt = cartItemRepository.findByCartAndProduct(cart, product);
        if (cartItemOpt.isPresent()) {
            cartItemRepository.delete(cartItemOpt.get());
            updateCartTotal(cart);
        }
        
        return cart;
    }
    
    public Cart clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
        cart.setTotalAmount(BigDecimal.ZERO);
        return cartRepository.save(cart);
    }
    
    public Cart getCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found for user"));
    }
    
    public List<CartItem> getCartItems(Long userId) {
        Cart cart = getCart(userId);
        return cartItemRepository.findByCartId(cart.getId());
    }
    
    public Long getCartItemCount(Long userId) {
        Cart cart = getCart(userId);
        return cartItemRepository.countByCartId(cart.getId());
    }
    
    public Long getTotalQuantity(Long userId) {
        Cart cart = getCart(userId);
        Long totalQuantity = cartItemRepository.sumQuantityByCartId(cart.getId());
        return totalQuantity != null ? totalQuantity : 0L;
    }
    
    private void updateCartTotal(Cart cart) {
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        cart.setTotalAmount(totalAmount);
        cartRepository.save(cart);
    }
}


