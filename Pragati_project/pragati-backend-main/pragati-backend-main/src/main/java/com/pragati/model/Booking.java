package com.pragati.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
    
    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;
    
    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, CONFIRMED, COMPLETED, CANCELLED
    
    @Column(name = "service_address", nullable = false, length = 500)
    private String serviceAddress;
    
    @Column(name = "contact_phone", nullable = false)
    private String contactPhone;
    
    @Column(length = 500)
    private String notes;
    
    @Column(nullable = false)
    private Double price; // Price at the time of booking

    // Add hours column - number of hours booked for the service
    @Column(name = "hours", nullable = false)
    private Integer hours = 1;

    // Total amount (price * hours)
    @Column(name = "total_amount", nullable = false)
    private Double totalAmount = 0.0;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        // timestamps
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // defensive: compute totalAmount if not set
        if (totalAmount == null || totalAmount == 0.0) {
            double p = (price != null) ? price : 0.0;
            int h = (hours != null) ? hours : 1;
            totalAmount = p * h;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // recompute totalAmount to keep it consistent if price/hours changed
        double p = (price != null) ? price : 0.0;
        int h = (hours != null) ? hours : 1;
        totalAmount = p * h;
    }
    
    // Constructors
    public Booking() {}
    
    public Booking(User user, Service service, LocalDate bookingDate, 
                   String serviceAddress, String contactPhone, Double price) {
        this.user = user;
        this.service = service;
        this.bookingDate = bookingDate;
        this.serviceAddress = serviceAddress;
        this.contactPhone = contactPhone;
        this.price = price;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Service getService() {
        return service;
    }
    
    public void setService(Service service) {
        this.service = service;
    }
    
    public LocalDate getBookingDate() {
        return bookingDate;
    }
    
    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getServiceAddress() {
        return serviceAddress;
    }
    
    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
    	this.price = price;
    }

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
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