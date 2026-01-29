package com.pragati.controller;

import com.pragati.dto.OrderDTO;
import com.pragati.dto.ProductDTO;
import com.pragati.dto.ServiceDTO;
import com.pragati.dto.BookingDTO;
import com.pragati.service.OrderService;
import com.pragati.service.ProductService;
import com.pragati.service.ServiceService;
import com.pragati.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
public class SellerController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ServiceService serviceService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private BookingService bookingService;
    
    /**
     * Get seller's own products
     * GET /api/seller/products
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 1,
     *     "name": "Handmade Bag",
     *     ...
     *   }
     * ]
     */
    @GetMapping("/products")
    public ResponseEntity<List<ProductDTO>> getSellerProducts() {
        List<ProductDTO> products = productService.getProductsBySeller();
        return ResponseEntity.ok(products);
    }
    
    /**
     * Get seller's own services
     * GET /api/seller/services
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/services")
    public ResponseEntity<List<ServiceDTO>> getSellerServices() {
        List<ServiceDTO> services = serviceService.getServicesByProvider();
        return ResponseEntity.ok(services);
    }
    
    /**
     * Get orders for seller's products
     * GET /api/seller/orders
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderDTO>> getSellerOrders() {
        List<OrderDTO> orders = orderService.getSellerOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Get bookings for seller's services
     * GET /api/seller/bookings
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDTO>> getProviderBookings() {
        List<BookingDTO> bookings = bookingService.getProviderBookings();
        return ResponseEntity.ok(bookings);
    }
}