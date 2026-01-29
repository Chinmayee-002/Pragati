package com.pragati.service;

import com.pragati.dto.ProductDTO;
import com.pragati.model.Order;
import com.pragati.model.Product;
import com.pragati.model.User;
import com.pragati.repository.OrderRepository;
import com.pragati.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * AI-based collaborative filtering recommendation
     * Recommends products based on user's purchase history and similar users
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getPersonalizedRecommendations(int limit) {
        User currentUser = authService.getCurrentUser();
        
        // Get user's purchase history
        List<Order> userOrders = orderRepository.findByUser(currentUser);
        
        if (userOrders.isEmpty()) {
            // New user - recommend popular products
            return getPopularProducts(limit);
        }
        
        // Extract categories from user's previous purchases
        Set<String> userCategories = userOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getCategory())
                .collect(Collectors.toSet());
        
        // Get products from similar categories
        List<Product> recommendedProducts = productRepository.findByIsActiveTrue()
                .stream()
                .filter(product -> userCategories.contains(product.getCategory()))
                .filter(product -> !hasUserPurchased(currentUser, product))
                .limit(limit)
                .collect(Collectors.toList());
        
        // If not enough recommendations, add popular products
        if (recommendedProducts.size() < limit) {
            List<Product> popularProducts = getPopularProductsList(limit - recommendedProducts.size());
            recommendedProducts.addAll(popularProducts);
        }
        
        return recommendedProducts.stream()
                .map(this::convertToDTO)
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * Collaborative filtering - Find similar users and recommend their purchases
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getCollaborativeRecommendations(int limit) {
        User currentUser = authService.getCurrentUser();
        
        // Get user's purchased product IDs
        Set<Long> userProductIds = orderRepository.findByUser(currentUser)
                .stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toSet());
        
        // Find all orders
        List<Order> allOrders = orderRepository.findAll();
        
        // Find users with similar purchase patterns
        Map<Long, Integer> similarityScores = new HashMap<>();
        
        for (Order order : allOrders) {
            if (!order.getUser().getId().equals(currentUser.getId())) {
                Set<Long> otherUserProducts = order.getOrderItems().stream()
                        .map(item -> item.getProduct().getId())
                        .collect(Collectors.toSet());
                
                // Calculate similarity (number of common products)
                long commonProducts = otherUserProducts.stream()
                        .filter(userProductIds::contains)
                        .count();
                
                if (commonProducts > 0) {
                    similarityScores.merge(order.getUser().getId(), 
                            (int) commonProducts, 
                            Integer::sum);
                }
            }
        }
        
        // Get products purchased by similar users
        List<Product> recommendedProducts = allOrders.stream()
                .filter(order -> similarityScores.containsKey(order.getUser().getId()))
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct())
                .filter(product -> !userProductIds.contains(product.getId()))
                .filter(Product::getIsActive)
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());
        
        return recommendedProducts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Content-based recommendation using product attributes
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getSimilarProducts(Long productId, int limit) {
        Product baseProduct = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        // Find products in same category with similar price range
        double priceMin = baseProduct.getPrice() * 0.7;
        double priceMax = baseProduct.getPrice() * 1.3;
        
        List<Product> similarProducts = productRepository.findByCategoryAndIsActiveTrue(
                baseProduct.getCategory())
                .stream()
                .filter(p -> !p.getId().equals(productId))
                .filter(p -> p.getPrice() >= priceMin && p.getPrice() <= priceMax)
                .limit(limit)
                .collect(Collectors.toList());
        
        return similarProducts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Trending products based on recent orders
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getTrendingProducts(int limit) {
        List<Order> recentOrders = orderRepository.findAll()
                .stream()
                .sorted((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()))
                .limit(100)
                .collect(Collectors.toList());
        
        Map<Long, Long> productFrequency = recentOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getId(),
                        Collectors.counting()
                ));
        
        List<Product> trendingProducts = productFrequency.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> productRepository.findById(entry.getKey()).orElse(null))
                .filter(Objects::nonNull)
                .filter(Product::getIsActive)
                .collect(Collectors.toList());
        
        return trendingProducts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper: Get popular products
     */
    private List<ProductDTO> getPopularProducts(int limit) {
        return getPopularProductsList(limit).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private List<Product> getPopularProductsList(int limit) {
        return productRepository.findByIsActiveTrue()
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper: Check if user has purchased a product
     */
    private boolean hasUserPurchased(User user, Product product) {
        return orderRepository.findByUser(user)
                .stream()
                .flatMap(order -> order.getOrderItems().stream())
                .anyMatch(item -> item.getProduct().getId().equals(product.getId()));
    }
    
    /**
     * Convert Product to ProductDTO
     */
    private ProductDTO convertToDTO(Product product) {
        Long sellerId = null;
        String sellerName = null;
        if (product.getSeller() != null) {
            try {
                sellerId = product.getSeller().getId();
                sellerName = product.getSeller().getName();
            } catch (Exception ignored) {}
        }
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getStock(),
                product.getImageUrl(),
                sellerId,
                sellerName,
                product.getIsActive()
        );
    }
}