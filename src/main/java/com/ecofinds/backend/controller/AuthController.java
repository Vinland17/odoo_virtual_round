package com.ecofinds.backend.controller;

import com.ecofinds.backend.document.User;
import com.ecofinds.backend.dto.LoginRequest;
import com.ecofinds.backend.dto.RegisterRequest;
import com.ecofinds.backend.dto.AuthResponse;
import com.ecofinds.backend.security.JwtUtil;
import com.ecofinds.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = new User();
            user.setEmail(request.getEmail());
            user.setUsername(request.getUsername());
            user.setPassword(request.getPassword());
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setPhone(request.getPhone());

            User savedUser = userService.registerUser(user);
            String token = jwtUtil.generateToken(savedUser.getId(), savedUser.getEmail());

            return ResponseEntity.ok(new AuthResponse(
                    token,
                    savedUser.getId(),
                    savedUser.getEmail(),
                    savedUser.getUsername(),
                    "User registered successfully"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Optional<User> userOpt = userService.authenticateUser(request.getEmail(), request.getPassword());

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                String token = jwtUtil.generateToken(user.getId(), user.getEmail());

                return ResponseEntity.ok(new AuthResponse(
                        token,
                        user.getId(),
                        user.getEmail(),
                        user.getUsername(),
                        "Login successful"
                ));
            } else {
                return ResponseEntity.badRequest().body("Invalid email or password");
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed: " + e.getMessage());
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateToken(token) && !jwtUtil.isTokenExpired(token)) {
                    String userId = jwtUtil.getUserIdFromToken(token);
                    String email = jwtUtil.getEmailFromToken(token);
                    return ResponseEntity.ok().body("Token is valid. User ID: " + userId + ", Email: " + email);
                }
            }
            return ResponseEntity.badRequest().body("Invalid token");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Token validation failed: " + e.getMessage());
        }
    }
}
