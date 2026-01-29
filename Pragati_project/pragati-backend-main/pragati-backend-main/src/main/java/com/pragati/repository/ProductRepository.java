package com.pragati.repository;

import com.pragati.model.Product;
import com.pragati.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByIsActiveTrue();
    
    List<Product> findBySeller(User seller);
    
    List<Product> findBySellerAndIsActive(User seller, Boolean isActive);
    
    List<Product> findByCategory(String category);
    
    List<Product> findByCategoryAndIsActiveTrue(String category);
    
    List<Product> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
}
