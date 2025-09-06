package com.ecofinds.backend.service;

import com.ecofinds.backend.document.CartItem;
import com.ecofinds.backend.document.Product;
import com.ecofinds.backend.repository.CartItemRepository;
import com.ecofinds.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    // Add item to cart
    public CartItem addToCart(String userId, String productId) {
        // Check if item already in cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (existingItem.isPresent()) {
            throw new RuntimeException("Item already in cart");
        }

        // Get product details
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Create cart item
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(productId);
        cartItem.setProductTitle(product.getTitle());
        cartItem.setProductPrice(product.getPrice());
        cartItem.setProductImage(product.getThumbnailImage());
        cartItem.setSellerId(product.getSellerId());
        cartItem.setSellerName(product.getSellerName());
        cartItem.setQuantity(1);
        cartItem.setTotalPrice(product.getPrice());
        cartItem.setAddedAt(LocalDateTime.now());

        return cartItemRepository.save(cartItem);
    }

    // Get user's cart
    public List<CartItem> getUserCart(String userId) {
        return cartItemRepository.findByUserIdAndAvailableTrue(userId);
    }

    // Remove item from cart
    public void removeFromCart(String userId, String productId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    // Clear user's cart
    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    // Get cart total
    public BigDecimal getCartTotal(String userId) {
        List<CartItem> cartItems = getUserCart(userId);
        return cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Get cart item count
    public long getCartItemCount(String userId) {
        return cartItemRepository.countByUserIdAndAvailableTrue(userId);
    }
}
