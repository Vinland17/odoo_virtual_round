package com.ecofinds.backend.document;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String username;
    private String password; // Will be encrypted
    private String firstName;
    private String lastName;
    private String phone;
    private String profileImage; // URL or path

    // Address fields
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;

    // User preferences
    private List<String> favoriteCategories;
    private boolean emailNotifications = true;

    // Timestamps
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    // User role
    private UserRole role = UserRole.USER;

    // Account status
    private boolean active = true;
}

enum UserRole {
    USER, ADMIN
}
