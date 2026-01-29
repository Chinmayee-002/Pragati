package com.pragati.controller;

import com.pragati.dto.ProductDTO;
import com.pragati.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {
    
    @Autowired
    private RecommendationService recommendationService;
    
    /**
     * Get personalized AI recommendations for logged-in user
     * GET /api/recommendations/personalized
     */
    @GetMapping("/personalized")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ProductDTO>> getPersonalizedRecommendations(
            @RequestParam(defaultValue = "6") int limit) {
        List<ProductDTO> recommendations = recommendationService.getPersonalizedRecommendations(limit);
        return ResponseEntity.ok(recommendations);
    }
    
    /**
     * Get collaborative filtering recommendations
     * GET /api/recommendations/collaborative
     */
    @GetMapping("/collaborative")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ProductDTO>> getCollaborativeRecommendations(
            @RequestParam(defaultValue = "6") int limit) {
        List<ProductDTO> recommendations = recommendationService.getCollaborativeRecommendations(limit);
        return ResponseEntity.ok(recommendations);
    }
    
    /**
     * Get similar products
     * GET /api/recommendations/similar/{productId}
     */
    @GetMapping("/similar/{productId}")
    public ResponseEntity<List<ProductDTO>> getSimilarProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "4") int limit) {
        List<ProductDTO> similar = recommendationService.getSimilarProducts(productId, limit);
        return ResponseEntity.ok(similar);
    }
    
    /**
     * Get trending products
     * GET /api/recommendations/trending
     */
    @GetMapping("/trending")
    public ResponseEntity<List<ProductDTO>> getTrendingProducts(
            @RequestParam(defaultValue = "6") int limit) {
        List<ProductDTO> trending = recommendationService.getTrendingProducts(limit);
        return ResponseEntity.ok(trending);
    }
}