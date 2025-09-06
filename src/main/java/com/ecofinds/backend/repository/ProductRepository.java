package com.ecofinds.backend.repository;

import com.ecofinds.backend.document.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    // Define Product enums here
    enum ProductCategory {
        ELECTRONICS, FASHION, HOME_GARDEN, BOOKS, SPORTS, AUTOMOTIVE, FURNITURE, TOYS, OTHER
    }

    enum ProductCondition {
        NEW, LIKE_NEW, GOOD, FAIR, POOR
    }

    enum ProductStatus {
        AVAILABLE, SOLD, RESERVED, INACTIVE
    }

    // Basic queries
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByCategory(ProductCategory category);
    List<Product> findBySellerId(String sellerId);

    // Available products (main query for homepage)
    Page<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status, Pageable pageable);

    // Search and filtering
    @Query("{'title': {'$regex': ?0, '$options': 'i'}, 'status': 'AVAILABLE'}")
    Page<Product> searchByTitle(String searchTerm, Pageable pageable);

    @Query("{'$and': [{'status': 'AVAILABLE'}, {'$or': [{'title': {'$regex': ?0, '$options': 'i'}}, {'description': {'$regex': ?0, '$options': 'i'}}, {'tags': {'$regex': ?0, '$options': 'i'}}]}]}")
    Page<Product> searchProducts(String searchTerm, Pageable pageable);

    // Price filtering
    Page<Product> findByStatusAndPriceBetweenOrderByCreatedAtDesc(ProductStatus status, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Category and condition filtering
    Page<Product> findByStatusAndCategoryOrderByCreatedAtDesc(ProductStatus status, ProductCategory category, Pageable pageable);
    Page<Product> findByStatusAndConditionOrderByCreatedAtDesc(ProductStatus status, ProductCondition condition, Pageable pageable);

    // Combined filters
    @Query("{'status': ?0, 'category': ?1, 'condition': ?2, 'price': {'$gte': ?3, '$lte': ?4}}")
    Page<Product> findWithFilters(ProductStatus status, ProductCategory category, ProductCondition condition, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Featured products
    List<Product> findByStatusAndFeaturedTrueOrderByCreatedAtDesc(ProductStatus status);

    // Location-based
    @Query("{'status': 'AVAILABLE', 'location': {'$regex': ?0, '$options': 'i'}}")
    Page<Product> findByLocation(String location, Pageable pageable);

    // Popular products (most viewed/liked)
    List<Product> findTop10ByStatusOrderByViewsDesc(ProductStatus status);
    List<Product> findTop10ByStatusOrderByLikesDesc(ProductStatus status);
}
