package com.pragati.controller;

import com.pragati.dto.ReviewDTO;
import com.pragati.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * Add or update review
     * POST /api/reviews
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "productId": 1,
     *   "rating": 5,
     *   "comment": "Excellent product!"
     * }
     * 
     * Response: 201 CREATED
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ReviewDTO> addReview(@Valid @RequestBody ReviewDTO reviewDTO) {
        ReviewDTO createdReview = reviewService.addReview(reviewDTO);
        return new ResponseEntity<>(createdReview, HttpStatus.CREATED);
    }
    
    /**
     * Get reviews for a product
     * GET /api/reviews/product/{productId}
     * 
     * Response: 200 OK
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ReviewDTO>> getProductReviews(@PathVariable Long productId) {
        List<ReviewDTO> reviews = reviewService.getProductReviews(productId);
        return ResponseEntity.ok(reviews);
    }
    
    /**
     * Get product rating summary
     * GET /api/reviews/product/{productId}/summary
     * 
     * Response: 200 OK
     * {
     *   "averageRating": 4.5,
     *   "totalReviews": 10
     * }
     */
    @GetMapping("/product/{productId}/summary")
    public ResponseEntity<Map<String, Object>> getProductRatingSummary(@PathVariable Long productId) {
        Map<String, Object> summary = reviewService.getProductRatingSummary(productId);
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Delete review
     * DELETE /api/reviews/{reviewId}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     */
    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }
}