package com.pragati.service;

import com.pragati.dto.ReviewDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.model.Product;
import com.pragati.model.Review;
import com.pragati.model.User;
import com.pragati.repository.ProductRepository;
import com.pragati.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class ReviewService {
@Autowired
private ReviewRepository reviewRepository;

@Autowired
private ProductRepository productRepository;

@Autowired
private AuthService authService;

/**
 * Add or update review
 */
@Transactional
public ReviewDTO addReview(ReviewDTO reviewDTO) {
    User currentUser = authService.getCurrentUser();
    
    Product product = productRepository.findById(reviewDTO.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", reviewDTO.getProductId()));
    
    // Check if user already reviewed this product
    Review existingReview = reviewRepository.findByProductAndUser(product, currentUser).orElse(null);
    
    Review review;
    if (existingReview != null) {
        // Update existing review
        existingReview.setRating(reviewDTO.getRating());
        existingReview.setComment(reviewDTO.getComment());
        review = reviewRepository.save(existingReview);
    } else {
        // Create new review
        review = new Review(product, currentUser, reviewDTO.getRating(), reviewDTO.getComment());
        review = reviewRepository.save(review);
    }
    
    return convertToDTO(review);
}

/**
 * Get reviews for a product
 */
@Transactional(readOnly = true)
public List<ReviewDTO> getProductReviews(Long productId) {
    Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
    
    return reviewRepository.findByProductOrderByCreatedAtDesc(product)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
}

/**
 * Get product rating summary
 */
@Transactional(readOnly = true)
public Map<String, Object> getProductRatingSummary(Long productId) {
    Double avgRating = reviewRepository.getAverageRatingByProductId(productId);
    Long totalReviews = reviewRepository.getReviewCountByProductId(productId);
    
    Map<String, Object> summary = new HashMap<>();
    summary.put("averageRating", avgRating != null ? avgRating : 0.0);
    summary.put("totalReviews", totalReviews);
    
    return summary;
}

/**
 * Delete review
 */
@Transactional
public void deleteReview(Long reviewId) {
    User currentUser = authService.getCurrentUser();
    
    Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new ResourceNotFoundException("Review", "id", reviewId));
    
    // Check if user owns this review
    if (!review.getUser().getId().equals(currentUser.getId())) {
        throw new BadRequestException("You can only delete your own reviews");
    }
    
    reviewRepository.delete(review);
}

/**
 * Convert Review to ReviewDTO
 */
private ReviewDTO convertToDTO(Review review) {
    return new ReviewDTO(
            review.getId(),
            review.getProduct().getId(),
            review.getRating(),
            review.getComment(),
            review.getUser().getName(),
            review.getCreatedAt().toString()
    );
}
}