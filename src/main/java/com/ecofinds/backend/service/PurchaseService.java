package com.ecofinds.backend.service;

import com.ecofinds.backend.document.Purchase;
import com.ecofinds.backend.document.CartItem;
import com.ecofinds.backend.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
public class PurchaseService {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // Create purchase from cart - simplified version
    public Purchase createPurchase(String userId, String buyerName, String buyerEmail) {
        List<CartItem> cartItems = cartService.getUserCart(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Purchase purchase = new Purchase();
        purchase.setOrderNumber("ECO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        purchase.setBuyerId(userId);
        purchase.setBuyerName(buyerName);
        purchase.setBuyerEmail(buyerEmail);

        // Create a simple purchase without complex inner classes for now
        purchase.setSubtotal(cartService.getCartTotal(userId));
        purchase.setTotalAmount(purchase.getSubtotal());
        purchase.setCreatedAt(LocalDateTime.now());

        // Save purchase
        Purchase savedPurchase = purchaseRepository.save(purchase);

        // Mark products as sold and clear cart
        cartItems.forEach(cartItem -> {
            productService.markAsSold(cartItem.getProductId());
        });
        cartService.clearCart(userId);

        return savedPurchase;
    }

    // Get user's purchase history
    public Page<Purchase> getUserPurchases(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return purchaseRepository.findByBuyerIdOrderByCreatedAtDesc(userId, pageable);
    }

    // Get purchase by ID
    public Optional<Purchase> getPurchaseById(String id) {
        return purchaseRepository.findById(id);
    }

    // Get all purchases for admin
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    // Update purchase - simplified
    public Purchase updatePurchase(String purchaseId, Purchase updatedPurchase) {
        return purchaseRepository.findById(purchaseId).map(purchase -> {
            purchase.setBuyerName(updatedPurchase.getBuyerName());
            purchase.setBuyerEmail(updatedPurchase.getBuyerEmail());
            purchase.setUpdatedAt(LocalDateTime.now());
            return purchaseRepository.save(purchase);
        }).orElseThrow(() -> new RuntimeException("Purchase not found"));
    }
}
