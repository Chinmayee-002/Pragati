package com.pragati.controller;

import com.pragati.service.PricePredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/price")
@CrossOrigin(origins = "*")
public class PricePredictionController {
    
    @Autowired
    private PricePredictionService pricePredictionService;
    
    /**
     * Get AI price suggestion
     * GET /api/ai/price/suggest?category=Handicraft&productName=Handmade Bag
     */
    @GetMapping("/suggest")
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> suggestPrice(
            @RequestParam String category,
            @RequestParam(required = false) String productName) {
        Map<String, Object> suggestion = pricePredictionService.suggestOptimalPrice(category, productName);
        return ResponseEntity.ok(suggestion);
    }
}
