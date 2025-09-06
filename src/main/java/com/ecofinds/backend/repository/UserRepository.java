package com.ecofinds.backend.repository;

import com.ecofinds.backend.document.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    // Define UserRole enum here
    enum UserRole {
        USER, ADMIN
    }

    // Authentication queries
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // User search and filtering
    List<User> findByActiveTrue();
    List<User> findByRole(UserRole role);

    @Query("{'$or': [{'firstName': {'$regex': ?0, '$options': 'i'}}, {'lastName': {'$regex': ?0, '$options': 'i'}}, {'username': {'$regex': ?0, '$options': 'i'}}]}")
    List<User> searchByName(String searchTerm);
}
