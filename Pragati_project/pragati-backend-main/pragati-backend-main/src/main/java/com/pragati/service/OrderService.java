package com.pragati.service;

import com.pragati.dto.OrderDTO;
import com.pragati.dto.OrderItemDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.model.Order;
import com.pragati.model.OrderItem;
import com.pragati.model.Product;
import com.pragati.model.User;
import com.pragati.repository.OrderRepository;
import com.pragati.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Place a new order
     */
    @Transactional
    public OrderDTO placeOrder(OrderDTO orderDTO) {
        User currentUser = authService.getCurrentUser();
        
        // Validate order items
        if (orderDTO.getItems() == null || orderDTO.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item");
        }
        
        // Create order
        Order order = new Order();
        order.setUser(currentUser);
        order.setDeliveryAddress(orderDTO.getDeliveryAddress());
        order.setContactPhone(orderDTO.getContactPhone());
        order.setStatus("PENDING");
        
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        
        // Process each order item
        for (OrderItemDTO itemDTO : orderDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDTO.getProductId()));
            
            // Check stock availability
            if (product.getStock() < itemDTO.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            }
            
            // Check if product is active
            if (!product.getIsActive()) {
                throw new BadRequestException("Product is not available: " + product.getName());
            }
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(product.getPrice()); // Lock price at order time
            orderItem.setOrder(order);
            
            orderItems.add(orderItem);
            
            // Calculate total
            totalAmount += product.getPrice() * itemDTO.getQuantity();
            
            // Reduce stock
            product.setStock(product.getStock() - itemDTO.getQuantity());
            productRepository.save(product);
        }
        
        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);
        
        Order savedOrder = orderRepository.save(order);
        
        return convertToDTO(savedOrder);
    }
    
    /**
     * Get orders for current user
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders() {
        User currentUser = authService.getCurrentUser();
        
        return orderRepository.findByUserOrderByOrderDateDesc(currentUser)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        
        // Check if user owns this order
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only view your own orders");
        }
        
        return convertToDTO(order);
    }
    
    /**
     * Get orders for seller (products they sell)
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getSellerOrders() {
        User currentUser = authService.getCurrentUser();
        
        return orderRepository.findOrdersBySellerId(currentUser.getId())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Update order status
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        
        // Validate status
        List<String> validStatuses = List.of("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(status)) {
            throw new BadRequestException("Invalid status: " + status);
        }
        
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Convert Order entity to OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(item -> new OrderItemDTO(
                        item.getProduct().getId(),
                        item.getQuantity(),
                        item.getProduct().getName(),
                        item.getPrice()
                ))
                .collect(Collectors.toList());
        
        return new OrderDTO(
                order.getId(),
                itemDTOs,
                order.getDeliveryAddress(),
                order.getContactPhone(),
                order.getTotalAmount(),
                order.getStatus()
        );
    }
}
