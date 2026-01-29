package com.pragati.service;

import com.pragati.model.Product;
import com.pragati.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PricePredictionService {
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * AI-based price suggestion for sellers
     * Uses market analysis and competitor pricing
     */
    public Map<String, Object> suggestOptimalPrice(String category, String productName) {
        List<Product> similarProducts = productRepository
                .findByCategoryAndIsActiveTrue(category);
        
        if (similarProducts.isEmpty()) {
            return Map.of(
                "suggestedPrice", 0.0,
                "message", "No similar products found for comparison"
            );
        }
        
        // Filter out products with null or non-positive price (defensive)
        List<Product> pricedProducts = similarProducts.stream()
                .filter(p -> p != null && p.getPrice() != null && p.getPrice() > 0)
                .collect(Collectors.toList());
        
        if (pricedProducts.isEmpty()) {
            return Map.of(
                "suggestedPrice", 0.0,
                "message", "No comparable products with valid prices found"
            );
        }
        
        // If a productName is provided, prefer exact/near matches to bias suggestion
        if (productName != null && !productName.trim().isEmpty()) {
            List<Product> nameMatches = productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(productName)
                    .stream()
                    .filter(p -> p.getPrice() != null && p.getPrice() > 0)
                    .collect(Collectors.toList());
            if (!nameMatches.isEmpty()) {
                // Use the average of name matches as a strong signal
                pricedProducts = nameMatches;
            }
        }
        
         // Calculate average price
        double avgPrice = pricedProducts.stream()
                .mapToDouble(Product::getPrice)
                .average()
                .orElse(0.0);
         
         // Calculate price range
        double minPrice = pricedProducts.stream()
                .mapToDouble(Product::getPrice)
                .min()
                .orElse(0.0);
        
        double maxPrice = pricedProducts.stream()
                .mapToDouble(Product::getPrice)
                .max()
                .orElse(0.0);
         
         // AI suggestion: slightly below average for competitive pricing
         double suggestedPrice = avgPrice * 0.95;
         
         Map<String, Object> result = new HashMap<>();
         result.put("suggestedPrice", Math.round(suggestedPrice * 100.0) / 100.0);
         result.put("averageMarketPrice", Math.round(avgPrice * 100.0) / 100.0);
         result.put("priceRange", Map.of(
             "min", Math.round(minPrice * 100.0) / 100.0,
             "max", Math.round(maxPrice * 100.0) / 100.0
         ));
         result.put("sampleCount", pricedProducts.size());
         result.put("competitorCount", similarProducts.size());
         result.put("recommendation", generatePriceRecommendation(suggestedPrice, avgPrice));
         
         return result;
     }
    
    private String generatePriceRecommendation(double suggested, double average) {
        if (suggested < average * 0.8) {
            return "Price is very competitive - good for quick sales!";
        } else if (suggested < average) {
            return "Competitive pricing - likely to attract buyers.";
        } else if (suggested < average * 1.2) {
            return "Moderate pricing - focus on product quality.";
        } else {
            return "Premium pricing - ensure exceptional quality.";
        }
    }
}