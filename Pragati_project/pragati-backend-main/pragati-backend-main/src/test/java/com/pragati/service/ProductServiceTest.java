package com.pragati.service;

import com.pragati.dto.ProductDTO;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.exception.UnauthorizedException;
import com.pragati.model.Product;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ProductService productService;

    private User seller;
    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        seller = new User();
        seller.setId(1L);
        seller.setName("Seller User");
        seller.setEmail("seller@example.com");
        seller.setRole(Role.WOMEN_SELLER);
        seller.setIsApproved(true);

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(100.0);
        product.setCategory("Handicraft");
        product.setStock(10);
        product.setSeller(seller);
        product.setIsActive(true);

        productDTO = new ProductDTO();
        productDTO.setName("Test Product");
        productDTO.setDescription("Test Description");
        productDTO.setPrice(100.0);
        productDTO.setCategory("Handicraft");
        productDTO.setStock(10);
    }

    @Test
    void testGetAllActiveProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByIsActiveTrue()).thenReturn(products);

        // When
        List<ProductDTO> result = productService.getAllActiveProducts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getName());
        verify(productRepository, times(1)).findByIsActiveTrue();
    }

    @Test
    void testGetProductById_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        ProductDTO result = productService.getProductById(1L);

        // Then
        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals(100.0, result.getPrice());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProductById_NotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getProductById(999L);
        });
    }

    @Test
    void testCreateProduct_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(seller);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        ProductDTO result = productService.createProduct(productDTO);

        // Then
        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testCreateProduct_NotSeller() {
        // Given
        User regularUser = new User();
        regularUser.setRole(Role.USER);
        when(authService.getCurrentUser()).thenReturn(regularUser);

        // When & Then
        assertThrows(UnauthorizedException.class, () -> {
            productService.createProduct(productDTO);
        });
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testCreateProduct_SellerNotApproved() {
        // Given
        seller.setIsApproved(false);
        when(authService.getCurrentUser()).thenReturn(seller);

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> {
            productService.createProduct(productDTO);
        });
        assertTrue(exception.getMessage().contains("not approved"));
    }

    @Test
    void testUpdateProduct_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(seller);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        productDTO.setName("Updated Product");
        productDTO.setPrice(150.0);

        // When
        ProductDTO result = productService.updateProduct(1L, productDTO);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_Unauthorized() {
        // Given
        User anotherSeller = new User();
        anotherSeller.setId(2L);
        anotherSeller.setRole(Role.WOMEN_SELLER);
        when(authService.getCurrentUser()).thenReturn(anotherSeller);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        assertThrows(UnauthorizedException.class, () -> {
            productService.updateProduct(1L, productDTO);
        });
    }

    @Test
    void testDeleteProduct_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(seller);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testSearchProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue("Test"))
                .thenReturn(products);

        // When
        List<ProductDTO> result = productService.searchProducts("Test");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1))
                .findByNameContainingIgnoreCaseAndIsActiveTrue("Test");
    }
}