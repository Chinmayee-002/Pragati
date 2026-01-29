package com.pragati.service;

import com.pragati.dto.OrderDTO;
import com.pragati.dto.OrderItemDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.model.*;
import com.pragati.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail("user@test.com");
        user.setRole(Role.USER);

        User seller = new User();
        seller.setId(2L);
        seller.setName("Seller");

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(100.0);
        product.setStock(10);
        product.setIsActive(true);
        product.setSeller(seller);

        OrderItemDTO itemDTO = new OrderItemDTO();
        itemDTO.setProductId(1L);
        itemDTO.setQuantity(2);

        orderDTO = new OrderDTO();
        orderDTO.setItems(Arrays.asList(itemDTO));
        orderDTO.setDeliveryAddress("123 Test Street");
        orderDTO.setContactPhone("1234567890");
    }

    @Test
    void testPlaceOrder_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(user);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        // When
        OrderDTO result = orderService.placeOrder(orderDTO);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(200.0, result.getTotalAmount()); // 2 * 100
        assertEquals("PENDING", result.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(productRepository, times(1)).save(any(Product.class)); // Stock updated
    }

    @Test
    void testPlaceOrder_EmptyCart() {
        // Given
        orderDTO.setItems(Arrays.asList());
        when(authService.getCurrentUser()).thenReturn(user);

        // When & Then
        assertThrows(BadRequestException.class, () -> {
            orderService.placeOrder(orderDTO);
        });
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testPlaceOrder_InsufficientStock() {
        // Given
        product.setStock(1); // Less than required quantity (2)
        when(authService.getCurrentUser()).thenReturn(user);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        Exception exception = assertThrows(BadRequestException.class, () -> {
            orderService.placeOrder(orderDTO);
        });
        assertTrue(exception.getMessage().contains("Insufficient stock"));
    }

    @Test
    void testPlaceOrder_ProductNotActive() {
        // Given
        product.setIsActive(false);
        when(authService.getCurrentUser()).thenReturn(user);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        Exception exception = assertThrows(BadRequestException.class, () -> {
            orderService.placeOrder(orderDTO);
        });
        assertTrue(exception.getMessage().contains("not available"));
    }

    @Test
    void testGetUserOrders_Success() {
        // Given
        Order order = new Order();
        order.setId(1L);
        order.setUser(user);
        order.setTotalAmount(200.0);
        order.setStatus("PENDING");

        when(authService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findByUserOrderByOrderDateDesc(user))
                .thenReturn(Arrays.asList(order));

        // When
        List<OrderDTO> result = orderService.getUserOrders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findByUserOrderByOrderDateDesc(user);
    }
}