package com.pragati.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragati.dto.ProductDTO;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.ProductRepository;
import com.pragati.repository.UserRepository;
import com.pragati.repository.OrderRepository;
import com.pragati.repository.ReviewRepository;
import com.pragati.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ProductControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext wac;

    // instantiate ObjectMapper in setup instead of autowiring
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    // Delete reviews first to avoid FK constraint when deleting products
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String sellerToken;
    private String userToken;

    @BeforeEach
    void setUp() {
        // Build MockMvc from the application context to avoid using @AutoConfigureMockMvc
        this.mockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(springSecurity())
                .build();

        // use a fresh ObjectMapper instance (tests do not require customized global bean)
        this.objectMapper = new ObjectMapper();

        // Clear repositories in safe order to avoid foreign key constraint issues
        orderRepository.deleteAll();
        reviewRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();

        // Create seller user
        User seller = new User();
        seller.setName("Test Seller");
        seller.setEmail("seller@test.com");
        seller.setPassword(passwordEncoder.encode("password123"));
        seller.setRole(Role.WOMEN_SELLER);
        seller.setIsApproved(true);
        seller.setIsActive(true);
        userRepository.save(seller);

        // Generate seller token
        UserDetails sellerDetails = org.springframework.security.core.userdetails.User
                .withUsername(seller.getEmail())
                .password(seller.getPassword())
                .roles(seller.getRole().name())
                .build();
        sellerToken = jwtUtil.generateToken(sellerDetails);

        // Create regular user
        User user = new User();
        user.setName("Test User");
        user.setEmail("user@test.com");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setRole(Role.USER);
        user.setIsApproved(true);
        user.setIsActive(true);
        userRepository.save(user);

        // Generate user token
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
        userToken = jwtUtil.generateToken(userDetails);
    }

    @Test
    void testGetAllProducts_Success() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testCreateProduct_Success() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setDescription("Test Description");
        productDTO.setPrice(100.0);
        productDTO.setCategory("Handicraft");
        productDTO.setStock(10);

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(100.0));
    }

    @Test
    void testCreateProduct_UnauthorizedUser() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setPrice(100.0);
        productDTO.setCategory("Handicraft");
        productDTO.setStock(10);

        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateProduct_MissingAuthToken() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setPrice(100.0);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isUnauthorized());
    }
}