package com.pragati.controller;

import com.pragati.dto.OrderDTO;
import com.pragati.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * Place new order (User only)
     * POST /api/orders
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "items": [
     *     {
     *       "productId": 1,
     *       "quantity": 2
     *     },
     *     {
     *       "productId": 3,
     *       "quantity": 1
     *     }
     *   ],
     *   "deliveryAddress": "123 Street, City, State",
     *   "contactPhone": "9876543210"
     * }
     * 
     * Response: 201 CREATED
     * {
     *   "id": 1,
     *   "items": [...],
     *   "deliveryAddress": "123 Street, City, State",
     *   "contactPhone": "9876543210",
     *   "totalAmount": 1500.0,
     *   "status": "PENDING"
     * }
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<OrderDTO> placeOrder(@Valid @RequestBody OrderDTO orderDTO) {
        OrderDTO createdOrder = orderService.placeOrder(orderDTO);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }
    
    /**
     * Get user's orders
     * GET /api/orders/my-orders
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 1,
     *     "items": [...],
     *     "deliveryAddress": "...",
     *     "contactPhone": "...",
     *     "totalAmount": 1500.0,
     *     "status": "PENDING"
     *   }
     * ]
     */
    @GetMapping("/my-orders")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<OrderDTO>> getUserOrders() {
        List<OrderDTO> orders = orderService.getUserOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Get order by ID
     * GET /api/orders/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }
    
    /**
     * Update order status (Admin only)
     * PUT /api/orders/{id}/status
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "status": "CONFIRMED" // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
     * }
     * 
     * Response: 200 OK
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusMap) {
        String status = statusMap.get("status");
        OrderDTO updatedOrder = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(updatedOrder);
    }
}
