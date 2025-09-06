package com.ecofinds.backend.controller;

import com.ecofinds.backend.document.Product;
import com.ecofinds.backend.security.JwtUtil;
import com.ecofinds.backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private JwtUtil jwtUtil;

    // Public endpoints
    @GetMapping("/public/all")
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<?> getProductById(@PathVariable String id) {
        Optional<Product> product = productService.getProductById(id);
        if (product.isPresent()) {
            productService.incrementViews(id); // Increment view count
            return ResponseEntity.ok(product.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/public/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Product> products = productService.searchProducts(q, page, size);
        return ResponseEntity.ok(products);
    }

    // Protected endpoints
    @PostMapping("/create")
    public ResponseEntity<?> createProduct(@RequestBody Product product,
                                           @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            product.setSellerId(userId);
            Product savedProduct = productService.createProduct(product);
            return ResponseEntity.ok(savedProduct);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create product: " + e.getMessage());
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable String id,
                                           @RequestBody Product product,
                                           @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            // Check if user owns this product
            Optional<Product> existingProduct = productService.getProductById(id);
            if (existingProduct.isPresent() && !existingProduct.get().getSellerId().equals(userId)) {
                // Fixed: Use status() method instead of forbidden()
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only update your own products");
            }

            Product updatedProduct = productService.updateProduct(id, product);
            return ResponseEntity.ok(updatedProduct);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update product: " + e.getMessage());
        }
    }

    @GetMapping("/my-products")
    public ResponseEntity<List<Product>> getMyProducts(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String userId = jwtUtil.getUserIdFromToken(token);

            List<Product> products = productService.getProductsBySeller(userId);
            return ResponseEntity.ok(products);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
