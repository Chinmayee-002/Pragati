package com.pragati.controller;

import com.pragati.dto.UserDTO;
import com.pragati.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    /**
     * Get all pending sellers (awaiting approval)
     * GET /api/admin/sellers/pending
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 2,
     *     "name": "Jane Doe",
     *     "email": "jane@example.com",
     *     "phone": "9876543210",
     *     "address": "...",
     *     "role": "WOMEN_SELLER",
     *     "isApproved": false,
     *     "isActive": true
     *   }
     * ]
     */
    @GetMapping("/sellers/pending")
    public ResponseEntity<List<UserDTO>> getPendingSellers() {
        List<UserDTO> sellers = adminService.getPendingSellers();
        return ResponseEntity.ok(sellers);
    }
    
    /**
     * Get all sellers
     * GET /api/admin/sellers
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/sellers")
    public ResponseEntity<List<UserDTO>> getAllSellers() {
        List<UserDTO> sellers = adminService.getAllSellers();
        return ResponseEntity.ok(sellers);
    }
    
    /**
     * Get all users
     * GET /api/admin/users
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get user by ID
     * GET /api/admin/users/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO user = adminService.getUserById(id);
        return ResponseEntity.ok(user);
    }
    
    /**
     * Approve seller
     * PUT /api/admin/sellers/{id}/approve
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "id": 2,
     *   "name": "Jane Doe",
     *   "email": "jane@example.com",
     *   "role": "WOMEN_SELLER",
     *   "isApproved": true,
     *   "isActive": true
     * }
     */
    @PutMapping("/sellers/{id}/approve")
    public ResponseEntity<UserDTO> approveSeller(@PathVariable Long id) {
        UserDTO seller = adminService.approveSeller(id);
        return ResponseEntity.ok(seller);
    }
    
    /**
     * Reject seller (or revoke approval)
     * PUT /api/admin/sellers/{id}/reject
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @PutMapping("/sellers/{id}/reject")
    public ResponseEntity<UserDTO> rejectSeller(@PathVariable Long id) {
        UserDTO seller = adminService.rejectSeller(id);
        return ResponseEntity.ok(seller);
    }
    
    /**
     * Block/Unblock user
     * PUT /api/admin/users/{id}/toggle-status
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "message": "User status updated successfully",
     *   "user": {...}
     * }
     */
    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id) {
        UserDTO user = adminService.toggleUserStatus(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User status updated successfully");
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

}