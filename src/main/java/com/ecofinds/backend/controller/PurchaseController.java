package com.ecofinds.backend.controller;

import com.ecofinds.backend.document.Purchase;
import com.ecofinds.backend.document.User;
import com.ecofinds.backend.security.JwtUtil;
import com.ecofinds.backend.service.PurchaseService;
import com.ecofinds.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "*")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            // Get user details
            Optional<User> userOpt = userService.getUserById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            User user = userOpt.get();
            Purchase purchase = purchaseService.createPurchase(
                    userId,
                    user.getFirstName() + " " + user.getLastName(),
                    user.getEmail()
            );

            return ResponseEntity.ok(purchase);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Checkout failed: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<Page<Purchase>> getPurchaseHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            Page<Purchase> purchases = purchaseService.getUserPurchases(userId, page, size);
            return ResponseEntity.ok(purchases);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPurchaseDetails(@PathVariable String id,
                                                @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            Optional<Purchase> purchase = purchaseService.getPurchaseById(id);
            if (purchase.isPresent() && purchase.get().getBuyerId().equals(userId)) {
                return ResponseEntity.ok(purchase.get());
            }

            return ResponseEntity.notFound().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to get purchase details: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Purchase>> getAllPurchases() {
        // This could be admin-only in production
        List<Purchase> purchases = purchaseService.getAllPurchases();
        return ResponseEntity.ok(purchases);
    }
}
