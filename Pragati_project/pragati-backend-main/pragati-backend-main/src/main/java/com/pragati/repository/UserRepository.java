package com.pragati.repository;

import com.pragati.model.Role;
import com.pragati.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Boolean existsByEmail(String email);
    
    List<User> findByRole(Role role);
    
    List<User> findByRoleAndIsApproved(Role role, Boolean isApproved);
    
    List<User> findByIsActive(Boolean isActive);
    
    // Find pending women sellers (not approved yet)
    List<User> findByRoleAndIsApprovedFalse(Role role);
}