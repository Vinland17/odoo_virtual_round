package com.ecofinds.backend.repository;

import com.ecofinds.backend.document.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {

    // Active categories
    List<Category> findByActiveTrueOrderBySortOrder();
    List<Category> findByActiveTrueOrderByName();

    // Category hierarchy
    List<Category> findByParentCategoryIdAndActiveTrue(String parentCategoryId);
    List<Category> findByParentCategoryIdIsNullAndActiveTrueOrderBySortOrder(); // Root categories

    // Search categories
    Optional<Category> findByNameIgnoreCase(String name);
    List<Category> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    // Category management
    boolean existsByName(String name);
}
