package com.pragati.model;

import jakarta.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private Integer quantity;
    
    // Price at the time of order — primary mapped column
    @Column(name = "price_at_purchase", nullable = false)
    private Double price;

    // Legacy DB column `price` (some schemas may still require it)
    @Column(name = "price", nullable = false, insertable = true, updatable = true)
    private Double dbPrice = 0.0;

    @PrePersist
    protected void onCreate() {
        if (price == null) {
            price = dbPrice != null ? dbPrice : 0.0;
        }
        if (dbPrice == null) {
            dbPrice = price != null ? price : 0.0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (dbPrice == null && price != null) {
            dbPrice = price;
        }
        if (price == null && dbPrice != null) {
            price = dbPrice;
        }
    }
    
    // Constructors
    public OrderItem() {}
    
    public OrderItem(Product product, Integer quantity, Double price) {
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.dbPrice = price != null ? price : 0.0;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public void setPrice(Double price) {
        this.price = price;
        this.dbPrice = price != null ? price : (dbPrice != null ? dbPrice : 0.0);
    }

    public Double getDbPrice() {
        return dbPrice;
    }

    public void setDbPrice(Double dbPrice) {
        this.dbPrice = dbPrice != null ? dbPrice : 0.0;
        if (this.price == null) {
            this.price = this.dbPrice;
        }
    }
}