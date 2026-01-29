package com.pragati.service;

import com.pragati.dto.ProductDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.exception.UnauthorizedException;
import com.pragati.model.Product;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Get all active products
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get product by ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        
        return convertToDTO(product);
    }
    
    /**
     * Get products by category
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        return productRepository.findByCategoryAndIsActiveTrue(category)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Search products by name
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get products by seller (for seller dashboard)
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsBySeller() {
        User currentUser = authService.getCurrentUser();
        
        // Return only active products for the seller dashboard
        return productRepository.findBySellerAndIsActive(currentUser, true)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Create new product (seller only)
     */
    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        User currentUser = authService.getCurrentUser();
        
        // Check if user is a seller
        if (currentUser.getRole() != Role.WOMEN_SELLER) {
            throw new UnauthorizedException("Only sellers can create products");
        }
        
        // Check if seller is approved
        if (!currentUser.getIsApproved()) {
            throw new BadRequestException("Your seller account is not approved yet");
        }
        
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setCategory(productDTO.getCategory());
        // default stock to 0 if not provided
        Integer stock = productDTO.getStock();
        if (stock == null) stock = 0;
        product.setStock(stock);
        product.setImageUrl(productDTO.getImageUrl());
        product.setSeller(currentUser);
        product.setIsActive(true);
        
        Product savedProduct = productRepository.save(product);
        
        return convertToDTO(savedProduct);
    }
    
    /**
     * Update product (seller only - own products)
     */
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        User currentUser = authService.getCurrentUser();
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        
        // Check if current user is the owner
        if (!product.getSeller().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only update your own products");
        }
        
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setCategory(productDTO.getCategory());
        Integer stock = productDTO.getStock();
        if (stock == null) stock = product.getStock() != null ? product.getStock() : 0;
        product.setStock(stock);
        product.setImageUrl(productDTO.getImageUrl());
        
        Product updatedProduct = productRepository.save(product);
        
        return convertToDTO(updatedProduct);
    }
    
    /**
     * Delete product (soft delete - deactivate)
     */
    @Transactional
    public void deleteProduct(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
        
        // Check if current user is the owner or admin
        if (!product.getSeller().getId().equals(currentUser.getId()) 
                && currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("You can only delete your own products");
        }
        
        product.setIsActive(false);
        productRepository.save(product);
    }
    
    /**
     * Convert Product entity to ProductDTO
     */
    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getStock(),
                product.getImageUrl(),
                product.getSeller().getId(),
                product.getSeller().getName(),
                product.getIsActive()
        );
    }
}