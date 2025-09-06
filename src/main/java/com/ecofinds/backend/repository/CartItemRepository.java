package com.ecofinds.backend.repository;

import com.ecofinds.backend.document.CartItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends MongoRepository<CartItem, String> {

    // User's cart
    List<CartItem> findByUserId(String userId);
    List<CartItem> findByUserIdAndAvailableTrue(String userId);

    // Check if item already in cart
    Optional<CartItem> findByUserIdAndProductId(String userId, String productId);
    boolean existsByUserIdAndProductId(String userId, String productId);

    // Remove items
    void deleteByUserId(String userId);
    void deleteByUserIdAndProductId(String userId, String productId);
    void deleteByProductId(String productId); // When product is deleted

    // Cart statistics
    long countByUserId(String userId);
    long countByUserIdAndAvailableTrue(String userId);
}
