package com.pragati.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class OrderDTO {
    
    private Long id;
    
    @NotEmpty(message = "Order must contain at least one item")
    private List<OrderItemDTO> items;
    
    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;
    
    @NotBlank(message = "Contact phone is required")
    private String contactPhone;
    
    private Double totalAmount;
    private String status;
    
    // Constructors
    public OrderDTO() {}
    
    public OrderDTO(Long id, List<OrderItemDTO> items, String deliveryAddress, 
                    String contactPhone, Double totalAmount, String status) {
        this.id = id;
        this.items = items;
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
        this.totalAmount = totalAmount;
        this.status = status;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public List<OrderItemDTO> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }
    
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public Double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
