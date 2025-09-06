package com.ecofinds.backend.controller;

import com.ecofinds.backend.document.CartItem;
import com.ecofinds.backend.security.JwtUtil;
import com.ecofinds.backend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, String> request,
                                       @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);
            String productId = request.get("productId");

            CartItem cartItem = cartService.addToCart(userId, productId);
            return ResponseEntity.ok(cartItem);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to add to cart: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getCart(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            List<CartItem> cartItems = cartService.getUserCart(userId);
            return ResponseEntity.ok(cartItems);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable String productId,
                                            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            cartService.removeFromCart(userId, productId);
            return ResponseEntity.ok().body("Item removed from cart");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to remove item: " + e.getMessage());
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            cartService.clearCart(userId);
            return ResponseEntity.ok().body("Cart cleared");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to clear cart: " + e.getMessage());
        }
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getCartTotal(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            BigDecimal total = cartService.getCartTotal(userId);
            return ResponseEntity.ok(total);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getCartCount(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            long count = cartService.getCartItemCount(userId);
            return ResponseEntity.ok(count);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
