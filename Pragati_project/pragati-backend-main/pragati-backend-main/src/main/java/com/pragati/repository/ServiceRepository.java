package com.pragati.repository;

import com.pragati.model.Service;
import com.pragati.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    
    List<Service> findByIsActiveTrue();
    
    List<Service> findByProvider(User provider);
    
    List<Service> findByProviderAndIsActive(User provider, Boolean isActive);
    
    List<Service> findByCategory(String category);
    
    List<Service> findByCategoryAndIsActiveTrue(String category);
    
    List<Service> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);

    // --- Legacy / fallback queries against a possible older `services` table ---
    // These native queries map columns from the legacy `services` table into the
    // column names expected by the current JPA mapping (service_name, price_per_hour, ...)
    @Query(value = "SELECT id, name AS service_name, description, price AS price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at FROM services WHERE is_active = true", nativeQuery = true)
    List<Service> findActiveFromLegacyServices();

    @Query(value = "SELECT id, name AS service_name, description, price AS price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at FROM services WHERE LOWER(name) LIKE LOWER(CONCAT('%', ?1, '%')) AND is_active = true", nativeQuery = true)
    List<Service> searchByNameFromLegacy(String name);

    @Query(value = "SELECT id, name AS service_name, description, price AS price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at FROM services WHERE category = ?1 AND is_active = true", nativeQuery = true)
    List<Service> findByCategoryFromLegacy(String category);

    @Query(value = "SELECT id, name AS service_name, description, price AS price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at FROM services WHERE provider_id = ?1", nativeQuery = true)
    List<Service> findByProviderIdFromLegacy(Long providerId);

    // Find by id in legacy table (return Optional to match JPA style)
    @Query(value = "SELECT id, name AS service_name, description, price AS price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at FROM services WHERE id = ?1", nativeQuery = true)
    Optional<Service> findByIdFromLegacy(Long id);
}