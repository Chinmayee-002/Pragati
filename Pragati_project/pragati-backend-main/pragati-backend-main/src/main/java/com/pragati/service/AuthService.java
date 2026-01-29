package com.pragati.service;

import com.pragati.dto.JwtResponse;
import com.pragati.dto.LoginRequest;
import com.pragati.dto.RegisterRequest;
import com.pragati.exception.BadRequestException;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.UserRepository;
import com.pragati.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    /**
     * Register a new user
     */
    @Transactional
    public JwtResponse register(RegisterRequest registerRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        
        // Create new user
        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        
        // Ensure phone is non-null to satisfy DB NOT NULL constraints if present
        String phone = registerRequest.getPhone();
        if (phone == null) {
            phone = "";
        }
        user.setPhone(phone);
        
        // Ensure address is not null to avoid similar issues
        String address = registerRequest.getAddress();
        if (address == null) {
            address = "";
        }
        user.setAddress(address);
        user.setRole(registerRequest.getRole());
        
        // Auto-approve USER and ADMIN, but not WOMEN_SELLER
        if (registerRequest.getRole() == Role.USER || registerRequest.getRole() == Role.ADMIN) {
            user.setIsApproved(true);
        } else {
            user.setIsApproved(false);
        }
        
        user.setIsActive(true);
        
        // Save user
        User savedUser = userRepository.save(user);
        
        // Generate JWT token
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(savedUser.getEmail())
                .password(savedUser.getPassword())
                .roles(savedUser.getRole().name())
                .build();
        
        String token = jwtUtil.generateToken(userDetails);
        
        return new JwtResponse(
                token,
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getIsApproved()
        );
    }
    
    /**
     * Login user
     */
    @Transactional(readOnly = true)
    public JwtResponse login(LoginRequest loginRequest) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Get user details
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));
        
        // Check if user is active
        if (!user.getIsActive()) {
            throw new BadRequestException("Your account has been deactivated");
        }
        
        // For WOMEN_SELLER, check if approved
        if (user.getRole() == Role.WOMEN_SELLER && !user.getIsApproved()) {
            throw new BadRequestException("Your account is pending approval from admin");
        }
        
        // Generate JWT token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        
        return new JwtResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getIsApproved()
        );
    }
    
    /**
     * Get current logged-in user
     */
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }
}