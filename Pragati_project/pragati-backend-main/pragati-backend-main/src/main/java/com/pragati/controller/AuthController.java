package com.pragati.controller;

import com.pragati.dto.JwtResponse;
import com.pragati.dto.LoginRequest;
import com.pragati.dto.RegisterRequest;
import com.pragati.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * Register new user
     * POST /api/auth/register
     * 
     * Request Body:
     * {
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "password": "password123",
     *   "phone": "9876543210",
     *   "address": "123 Street, City",
     *   "role": "USER" // or "WOMEN_SELLER" or "ADMIN"
     * }
     * 
     * Response: 201 CREATED
     * {
     *   "token": "jwt_token_here",
     *   "type": "Bearer",
     *   "id": 1,
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "role": "USER",
     *   "isApproved": true
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        JwtResponse response = authService.register(registerRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    /**
     * Login user
     * POST /api/auth/login
     * 
     * Request Body:
     * {
     *   "email": "john@example.com",
     *   "password": "password123"
     * }
     * 
     * Response: 200 OK
     * {
     *   "token": "jwt_token_here",
     *   "type": "Bearer",
     *   "id": 1,
     *   "name": "John Doe",
     *   "email": "john@example.com",
     *   "role": "USER",
     *   "isApproved": true
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Test endpoint to verify authentication
     * GET /api/auth/me
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "message": "Authenticated",
     *   "user": {
     *     "id": 1,
     *     "name": "John Doe",
     *     "email": "john@example.com",
     *     "role": "USER"
     *   }
     * }
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        var currentUser = authService.getCurrentUser();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Authenticated");
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", currentUser.getId());
        userInfo.put("name", currentUser.getName());
        userInfo.put("email", currentUser.getEmail());
        userInfo.put("role", currentUser.getRole());
        userInfo.put("isApproved", currentUser.getIsApproved());
        
        response.put("user", userInfo);
        
        return ResponseEntity.ok(response);
    }
}