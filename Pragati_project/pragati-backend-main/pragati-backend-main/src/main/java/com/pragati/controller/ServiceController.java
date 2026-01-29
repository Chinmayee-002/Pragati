package com.pragati.controller;

import com.pragati.dto.ServiceDTO;
import com.pragati.service.ServiceService;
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
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class ServiceController {
    
    @Autowired
    private ServiceService serviceService;
    
    /**
     * Get all active services (Public)
     * GET /api/services
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 1,
     *     "name": "House Cleaning",
     *     "description": "Professional house cleaning service",
     *     "price": 300.0,
     *     "category": "Maid",
     *     "durationHours": 4,
     *     "imageUrl": "https://...",
     *     "providerId": 3,
     *     "providerName": "Mary Smith",
     *     "isActive": true
     *   }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<ServiceDTO>> getAllServices() {
        List<ServiceDTO> services = serviceService.getAllActiveServices();
        return ResponseEntity.ok(services);
    }
    
    /**
     * Get service by ID (Public)
     * GET /api/services/{id}
     * 
     * Response: 200 OK
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServiceDTO> getServiceById(@PathVariable Long id) {
        ServiceDTO service = serviceService.getServiceById(id);
        return ResponseEntity.ok(service);
    }
    
    /**
     * Get services by category (Public)
     * GET /api/services/category/{category}
     * 
     * Example: GET /api/services/category/Maid
     * 
     * Response: 200 OK
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ServiceDTO>> getServicesByCategory(@PathVariable String category) {
        List<ServiceDTO> services = serviceService.getServicesByCategory(category);
        return ResponseEntity.ok(services);
    }
    
    /**
     * Search services by name (Public)
     * GET /api/services/search?name={name}
     * 
     * Example: GET /api/services/search?name=cleaning
     * 
     * Response: 200 OK
     */
    @GetMapping("/search")
    public ResponseEntity<List<ServiceDTO>> searchServices(@RequestParam String name) {
        List<ServiceDTO> services = serviceService.searchServices(name);
        return ResponseEntity.ok(services);
    }
    
    /**
     * Create new service (Seller only)
     * POST /api/services
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "name": "House Cleaning",
     *   "description": "Professional house cleaning service",
     *   "price": 300.0,
     *   "category": "Maid",
     *   "durationHours": 4,
     *   "imageUrl": "https://example.com/image.jpg"
     * }
     * 
     * Response: 201 CREATED
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<ServiceDTO> createService(@Valid @RequestBody ServiceDTO serviceDTO) {
        ServiceDTO createdService = serviceService.createService(serviceDTO);
        return new ResponseEntity<>(createdService, HttpStatus.CREATED);
    }
    
    /**
     * Update service (Seller only - own services)
     * PUT /api/services/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body: Same as create
     * 
     * Response: 200 OK
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<ServiceDTO> updateService(
            @PathVariable Long id,
            @Valid @RequestBody ServiceDTO serviceDTO) {
        ServiceDTO updatedService = serviceService.updateService(id, serviceDTO);
        return ResponseEntity.ok(updatedService);
    }
    
    /**
     * Delete service (Seller only - own services)
     * DELETE /api/services/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "message": "Service deleted successfully"
     * }
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteService(@PathVariable Long id) {
        serviceService.deleteService(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Service deleted successfully");
        
        return ResponseEntity.ok(response);
    }
}