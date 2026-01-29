package com.pragati.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_offerings")
public class Service {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Service name is required")
    @Column(name = "service_name", nullable = false)
    private String name;

    // Legacy column mapping: some schemas still have a `name` column (legacy `services` table).
    // We write to it as well on persist/update to remain compatible with DBs that keep both columns
    // and may have NOT NULL constraints.
    @Column(name = "name")
    private String legacyName;
    
    @Column(length = 1000)
    private String description;
    
    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be positive")
    @Column(name = "price_per_hour", nullable = false)
    private Double price;

    // Legacy price column (older schema used `price`)
    @Column(name = "price")
    private Double legacyPrice;
    
    @NotBlank(message = "Category is required")
    private String category; // e.g., "Maid", "Cooking", "Tailoring"
    
    @Column(name = "duration_hours")
    private Integer durationHours; // Service duration
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private User provider;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // keep legacy columns in sync if they exist in the schema
        if (this.legacyName == null || this.legacyName.isEmpty()) {
            this.legacyName = this.name;
        }
        if (this.legacyPrice == null) {
            this.legacyPrice = this.price;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // keep legacy columns in sync
        this.legacyName = this.name;
        this.legacyPrice = this.price;
    }
    
    // Constructors
    public Service() {}
    
    public Service(String name, String description, Double price, String category, User provider) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.provider = provider;
        this.legacyName = name;
        this.legacyPrice = price;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        this.legacyName = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
        this.legacyPrice = price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Integer getDurationHours() {
        return durationHours;
    }
    
    public void setDurationHours(Integer durationHours) {
        this.durationHours = durationHours;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public User getProvider() {
        return provider;
    }
    
    public void setProvider(User provider) {
        this.provider = provider;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}