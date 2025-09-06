package com.ecofinds.backend.document;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cart_items")
public class CartItem {
    @Id
    private String id;

    @Indexed
    private String userId; // Reference to User id

    @Indexed
    private String productId; // Reference to Product id

    // Product snapshot (in case product gets deleted/modified)
    private String productTitle;
    private BigDecimal productPrice;
    private String productImage;
    private String sellerId;
    private String sellerName;

    // Cart item details
    private int quantity = 1; // Usually 1 for second-hand items
    private BigDecimal totalPrice;

    // Status
    private boolean available = true; // False if product becomes unavailable

    // Timestamps
    private LocalDateTime addedAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
