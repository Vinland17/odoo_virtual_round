package com.ecofinds.backend.repository;

import com.ecofinds.backend.document.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRepository extends MongoRepository<Purchase, String> {

    // Define Purchase enums here
    enum PurchaseStatus {
        PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED, REFUNDED
    }

    enum PaymentMethod {
        CASH, UPI, CARD, BANK_TRANSFER
    }

    enum DeliveryMethod {
        PICKUP, HOME_DELIVERY, MEETUP
    }

    // User purchase history
    Page<Purchase> findByBuyerIdOrderByCreatedAtDesc(String buyerId, Pageable pageable);
    List<Purchase> findByBuyerIdOrderByCreatedAtDesc(String buyerId);

    // Order management
    Optional<Purchase> findByOrderNumber(String orderNumber);
    List<Purchase> findByStatus(PurchaseStatus status);

    // Seller's sales
    @Query("{'items.sellerId': ?0}")
    Page<Purchase> findPurchasesBySellerId(String sellerId, Pageable pageable);

    // Date range queries
    List<Purchase> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<Purchase> findByBuyerIdAndCreatedAtBetweenOrderByCreatedAtDesc(String buyerId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Status tracking
    List<Purchase> findByBuyerIdAndStatus(String buyerId, PurchaseStatus status);

    // Statistics
    long countByBuyerId(String buyerId);
    long countByStatus(PurchaseStatus status);

    @Query(value = "{'buyerId': ?0}", count = true)
    long countTotalPurchasesByUser(String buyerId);
}
