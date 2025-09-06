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
@Document(collection = "purchases")
public class Purchase {
    @Id
    private String id;

    // Order details
    private String orderNumber; // Human-readable order number

    @Indexed
    private String buyerId; // Reference to User id
    private String buyerName;
    private String buyerEmail;

    // Items purchased
    private List<PurchaseItem> items;

    // Financial details
    private BigDecimal subtotal;
    private BigDecimal tax = BigDecimal.ZERO;
    private BigDecimal shippingCost = BigDecimal.ZERO;
    private BigDecimal totalAmount;

    // Delivery information
    private DeliveryAddress deliveryAddress;
    private DeliveryMethod deliveryMethod = DeliveryMethod.PICKUP;

    // Status tracking
    private PurchaseStatus status = PurchaseStatus.PENDING;
    private String statusNotes;

    // Payment information
    private PaymentMethod paymentMethod = PaymentMethod.CASH;
    private String paymentTransactionId;
    private boolean paymentCompleted = false;

    // Timestamps
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private LocalDateTime completedAt;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class PurchaseItem {
    private String productId;
    private String productTitle;
    private BigDecimal price;
    private int quantity;
    private BigDecimal totalPrice;
    private String sellerId;
    private String sellerName;
    private String productImage;
}

@Data
@NoArgsConstructor
@AllArgsConstructor
class DeliveryAddress {
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String contactPhone;
}

enum PurchaseStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED, REFUNDED
}

enum PaymentMethod {
    CASH, UPI, CARD, BANK_TRANSFER
}

enum DeliveryMethod {
    PICKUP, HOME_DELIVERY, MEETUP
}
