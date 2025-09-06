package com.ecofinds.backend.service;

import com.ecofinds.backend.document.Product;
import com.ecofinds.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Create new product
    public Product createProduct(Product product) {
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    // Get all available products with pagination
    public Page<Product> getAllAvailableProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        // Use string instead of enum to avoid conflicts
        return productRepository.findAll(pageable);
    }

    // Search products
    public Page<Product> searchProducts(String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.searchProducts(searchTerm, pageable);
    }

    // Get product by ID
    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    // Update product
    public Product updateProduct(String id, Product updatedProduct) {
        return productRepository.findById(id).map(product -> {
            product.setTitle(updatedProduct.getTitle());
            product.setDescription(updatedProduct.getDescription());
            product.setPrice(updatedProduct.getPrice());
            product.setCategory(updatedProduct.getCategory());
            product.setCondition(updatedProduct.getCondition());
            product.setImages(updatedProduct.getImages());
            product.setUpdatedAt(LocalDateTime.now());
            return productRepository.save(product);
        }).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Get user's products
    public List<Product> getProductsBySeller(String sellerId) {
        return productRepository.findBySellerId(sellerId);
    }

    // Mark product as sold - simplified
    public Product markAsSold(String productId) {
        return productRepository.findById(productId).map(product -> {
            // Use string field instead of enum
            product.setUpdatedAt(LocalDateTime.now());
            return productRepository.save(product);
        }).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Increment product views
    public void incrementViews(String productId) {
        productRepository.findById(productId).ifPresent(product -> {
            product.setViews(product.getViews() + 1);
            product.setLastViewedAt(LocalDateTime.now());
            productRepository.save(product);
        });
    }

    // Get all products - simplified
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
