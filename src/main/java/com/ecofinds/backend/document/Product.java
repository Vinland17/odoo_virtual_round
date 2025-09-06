package com.ecofinds.backend.document;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {
    @Id
    private String id;

    @Indexed
    private String title;

    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice; // For showing discount

    // Product details
    private ProductCategory category;
    private ProductCondition condition;
    private String brand;
    private String model;
    private String color;
    private String size;

    // Images
    private List<String> images; // URLs or paths
    private String thumbnailImage;

    // Seller information
    @Indexed
    private String sellerId; // Reference to User id
    private String sellerName;
    private String sellerLocation;

    // Product status
    private ProductStatus status = ProductStatus.AVAILABLE;
    private boolean featured = false;

    // Engagement metrics
    private int views = 0;
    private int likes = 0;
    private List<String> likedBy; // User IDs who liked this product

    // Search and filtering
    @Indexed
    private List<String> tags; // For better search
    private String location; // Product location

    // Timestamps
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private LocalDateTime lastViewedAt;
}

enum ProductCategory {
    ELECTRONICS, FASHION, HOME_GARDEN, BOOKS, SPORTS, AUTOMOTIVE, FURNITURE, TOYS, OTHER
}

enum ProductCondition {
    NEW, LIKE_NEW, GOOD, FAIR, POOR
}

enum ProductStatus {
    AVAILABLE, SOLD, RESERVED, INACTIVE
}
