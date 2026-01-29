package com.pragati.service;

import com.pragati.dto.UserDTO;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Get all pending sellers (not approved)
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getPendingSellers() {
        return userRepository.findByRoleAndIsApprovedFalse(Role.WOMEN_SELLER)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all sellers
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getAllSellers() {
        return userRepository.findByRole(Role.WOMEN_SELLER)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Approve seller
     */
    @Transactional
    public UserDTO approveSeller(Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", sellerId));
        
        if (seller.getRole() != Role.WOMEN_SELLER) {
            throw new IllegalArgumentException("User is not a seller");
        }
        
        seller.setIsApproved(true);
        User updatedSeller = userRepository.save(seller);
        
        return convertToDTO(updatedSeller);
    }
    
    /**
     * Reject seller (or revoke approval)
     */
    @Transactional
    public UserDTO rejectSeller(Long sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", sellerId));
        
        if (seller.getRole() != Role.WOMEN_SELLER) {
            throw new IllegalArgumentException("User is not a seller");
        }
        
        seller.setIsApproved(false);
        User updatedSeller = userRepository.save(seller);
        return convertToDTO(updatedSeller);
    }

    /**
     * Block/unblock user
     */
    @Transactional
    public UserDTO toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        user.setIsActive(!user.getIsActive());
        User updatedUser = userRepository.save(user);
        
        return convertToDTO(updatedUser);
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        return convertToDTO(user);
    }

    /**
     * Convert User entity to UserDTO
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole(),
                user.getIsApproved(),
                user.getIsActive()
        );
    }
    }