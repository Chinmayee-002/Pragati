package com.pragati.controller;

import com.pragati.dto.BookingDTO;
import com.pragati.service.BookingService;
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
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {
    
    @Autowired
    private BookingService bookingService;
    
    /**
     * Create new booking (User only)
     * POST /api/bookings
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "serviceId": 1,
     *   "bookingDate": "2024-02-15",
     *   "serviceAddress": "123 Street, City, State",
     *   "contactPhone": "9876543210",
     *   "notes": "Please arrive before 10 AM"
     * }
     * 
     * Response: 201 CREATED
     * {
     *   "id": 1,
     *   "serviceId": 1,
     *   "bookingDate": "2024-02-15",
     *   "serviceAddress": "123 Street, City, State",
     *   "contactPhone": "9876543210",
     *   "notes": "Please arrive before 10 AM",
     *   "serviceName": "House Cleaning",
     *   "providerName": "Mary Smith",
     *   "price": 300.0,
     *   "status": "PENDING"
     * }
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BookingDTO> createBooking(@Valid @RequestBody BookingDTO bookingDTO) {
        BookingDTO createdBooking = bookingService.createBooking(bookingDTO);
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }
    
    /**
     * Get user's bookings
     * GET /api/bookings/my-bookings
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 1,
     *     "serviceId": 1,
     *     "bookingDate": "2024-02-15",
     *     "serviceAddress": "...",
     *     "contactPhone": "...",
     *     "notes": "...",
     *     "serviceName": "House Cleaning",
     *     "providerName": "Mary Smith",
     *     "price": 300.0,
     *     "status": "PENDING"
     *   }
     * ]
     */
    @GetMapping("/my-bookings")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<BookingDTO>> getUserBookings() {
        List<BookingDTO> bookings = bookingService.getUserBookings();
        return ResponseEntity.ok(bookings);
    }
    
    /**
     * Get booking by ID
     * GET /api/bookings/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BookingDTO> getBookingById(@PathVariable Long id) {
        BookingDTO booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(booking);
    }
    
    /**
     * Update booking status (Admin only)
     * PUT /api/bookings/{id}/status
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "status": "CONFIRMED" // PENDING, CONFIRMED, COMPLETED, CANCELLED
     * }
     * 
     * Response: 200 OK
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusMap) {
        String status = statusMap.get("status");
        BookingDTO updatedBooking = bookingService.updateBookingStatus(id, status);
        return ResponseEntity.ok(updatedBooking);
    }
    
    /**
     * Cancel booking (User - own bookings)
     * DELETE /api/bookings/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "message": "Booking cancelled successfully"
     * }
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Booking cancelled successfully");
        
        return ResponseEntity.ok(response);
    }
}
