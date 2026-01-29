package com.pragati.service;

import com.pragati.dto.ServiceDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.exception.UnauthorizedException;
import com.pragati.model.Role;
import com.pragati.model.User;
import com.pragati.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
public class ServiceService {
    
    @Autowired
    private ServiceRepository serviceRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Get all active services
     */
    @Transactional(readOnly = true)
    public List<ServiceDTO> getAllActiveServices() {
        List<com.pragati.model.Service> services = serviceRepository.findByIsActiveTrue();
        if (services == null || services.isEmpty()) {
            // try legacy table
            services = serviceRepository.findActiveFromLegacyServices();
        }
        return services.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    // If the primary table `service_offerings` is empty, try loading from a legacy `services` table
    @Transactional(readOnly = true)
    public List<ServiceDTO> getAllActiveServicesWithFallback() {
        List<com.pragati.model.Service> services = serviceRepository.findByIsActiveTrue();
        if (services == null || services.isEmpty()) {
            services = serviceRepository.findActiveFromLegacyServices();
        }
        return services.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get service by ID
     */
    @Transactional(readOnly = true)
    public ServiceDTO getServiceById(Long id) {
        com.pragati.model.Service service = serviceRepository.findById(id)
                .orElse(null);

        // fallback to legacy table if not found
        if (service == null) {
            service = serviceRepository.findByIdFromLegacy(id).orElse(null);
        }

        if (service == null) {
            throw new ResourceNotFoundException("Service", "id", id);
        }

        return convertToDTO(service);
    }
    
    /**
     * Get services by category
     */
    @Transactional(readOnly = true)
    public List<ServiceDTO> getServicesByCategory(String category) {
        List<com.pragati.model.Service> services = serviceRepository.findByCategoryAndIsActiveTrue(category);
        if (services == null || services.isEmpty()) {
            services = serviceRepository.findByCategoryFromLegacy(category);
        }
        return services.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Search services by name
     */
    @Transactional(readOnly = true)
    public List<ServiceDTO> searchServices(String name) {
        List<com.pragati.model.Service> services = serviceRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name);
        if (services == null || services.isEmpty()) {
            services = serviceRepository.searchByNameFromLegacy(name);
        }
        return services.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get services by provider (for seller dashboard)
     */
    @Transactional(readOnly = true)
    public List<ServiceDTO> getServicesByProvider() {
        User currentUser = authService.getCurrentUser();
        
        List<com.pragati.model.Service> services = serviceRepository.findByProvider(currentUser);
        if (services == null || services.isEmpty()) {
            services = serviceRepository.findByProviderIdFromLegacy(currentUser.getId());
        }
        return services.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Create new service (seller only)
     */
    @Transactional
    public ServiceDTO createService(ServiceDTO serviceDTO) {
        User currentUser = authService.getCurrentUser();
        
        // Check if user is a seller
        if (currentUser.getRole() != Role.WOMEN_SELLER) {
            throw new UnauthorizedException("Only sellers can create services");
        }
        
        // Check if seller is approved
        if (!currentUser.getIsApproved()) {
            throw new BadRequestException("Your seller account is not approved yet");
        }

        // Defensive validation: ensure name and price are provided
        if (serviceDTO.getName() == null || serviceDTO.getName().trim().isEmpty()) {
            throw new BadRequestException("Service name is required");
        }
        if (serviceDTO.getPrice() == null) {
            throw new BadRequestException("Service price is required");
        }
        
        com.pragati.model.Service service = new com.pragati.model.Service();
        service.setName(serviceDTO.getName());
        service.setDescription(serviceDTO.getDescription());
        service.setPrice(serviceDTO.getPrice());
        service.setCategory(serviceDTO.getCategory());
        service.setDurationHours(serviceDTO.getDurationHours());
        service.setImageUrl(serviceDTO.getImageUrl());
        service.setProvider(currentUser);
        service.setIsActive(true);
        
        try {
            com.pragati.model.Service savedService = serviceRepository.save(service);
            return convertToDTO(savedService);
        } catch (DataIntegrityViolationException ex) {
            // Map DB constraint failures to a friendly message
            Throwable root = ex.getRootCause();
            String msg = (root != null) ? root.getMessage() : ex.getMessage();
            if (msg != null && msg.toLowerCase().contains("service_name")) {
                throw new BadRequestException("Database rejected the insert: 'service_name' is required");
            }
            if (msg != null && msg.toLowerCase().contains("price_per_hour")) {
                throw new BadRequestException("Database rejected the insert: 'price_per_hour' is required");
            }
            throw ex;
        }
    }
    
    /**
     * Update service (seller only - own services)
     */
    @Transactional
    public ServiceDTO updateService(Long id, ServiceDTO serviceDTO) {
        User currentUser = authService.getCurrentUser();
        
        com.pragati.model.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "id", id));
        
        // Check if current user is the owner
        if (!service.getProvider().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only update your own services");
        }
        
        service.setName(serviceDTO.getName());
        service.setDescription(serviceDTO.getDescription());
        service.setPrice(serviceDTO.getPrice());
        service.setCategory(serviceDTO.getCategory());
        service.setDurationHours(serviceDTO.getDurationHours());
        service.setImageUrl(serviceDTO.getImageUrl());
        
        com.pragati.model.Service updatedService = serviceRepository.save(service);
        
        return convertToDTO(updatedService);
    }
    
    /**
     * Delete service (soft delete - deactivate)
     */
    @Transactional
    public void deleteService(Long id) {
        User currentUser = authService.getCurrentUser();
        
        com.pragati.model.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "id", id));
        
        // Check if current user is the owner or admin
        if (!service.getProvider().getId().equals(currentUser.getId()) 
                && currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("You can only delete your own services");
        }
        
        service.setIsActive(false);
        serviceRepository.save(service);
    }
    
    /**
     * Convert Service entity to ServiceDTO
     */
    private ServiceDTO convertToDTO(com.pragati.model.Service service) {
        Long providerId = null;
        String providerName = null;
        if (service.getProvider() != null) {
            try {
                providerId = service.getProvider().getId();
                providerName = service.getProvider().getName();
            } catch (Exception ignored) {
                // provider may be a value not hydrated by native query; leave nulls
            }
        }
        return new ServiceDTO(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getCategory(),
                service.getDurationHours(),
                service.getImageUrl(),
                providerId,
                providerName,
                service.getIsActive()
        );
    }
}