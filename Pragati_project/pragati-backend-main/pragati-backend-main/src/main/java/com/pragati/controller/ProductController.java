package com.pragati.controller;

import com.pragati.dto.ProductDTO;
import com.pragati.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    /**
     * Get all active products (Public)
     * GET /api/products
     * 
     * Response: 200 OK
     * [
     *   {
     *     "id": 1,
     *     "name": "Handmade Bag",
     *     "description": "Beautiful handmade bag",
     *     "price": 500.0,
     *     "category": "Handicraft",
     *     "stock": 10,
     *     "imageUrl": "https://...",
     *     "sellerId": 2,
     *     "sellerName": "Jane Doe",
     *     "isActive": true
     *   }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> products = productService.getAllActiveProducts();
        return ResponseEntity.ok(products);
    }
    
    /**
     * Get product by ID (Public)
     * GET /api/products/{id}
     * 
     * Response: 200 OK
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }
    
    /**
     * Get products by category (Public)
     * GET /api/products/category/{category}
     * 
     * Example: GET /api/products/category/Handicraft
     * 
     * Response: 200 OK
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Search products by name (Public)
     * GET /api/products/search?name={name}
     * 
     * Example: GET /api/products/search?name=bag
     * 
     * Response: 200 OK
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String name) {
        List<ProductDTO> products = productService.searchProducts(name);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Create new product (Seller only)
     * POST /api/products
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body:
     * {
     *   "name": "Handmade Bag",
     *   "description": "Beautiful handmade bag",
     *   "price": 500.0,
     *   "category": "Handicraft",
     *   "stock": 10,
     *   "imageUrl": "https://example.com/image.jpg"
     * }
     * 
     * Response: 201 CREATED
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }
    
    /**
     * Update product (Seller only - own products)
     * PUT /api/products/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Request Body: Same as create
     * 
     * Response: 200 OK
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }
    
    /**
     * Delete product (Seller only - own products)
     * DELETE /api/products/{id}
     * Headers: Authorization: Bearer {token}
     * 
     * Response: 200 OK
     * {
     *   "message": "Product deleted successfully"
     * }
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('WOMEN_SELLER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product deleted successfully");
        
        return ResponseEntity.ok(response);
    }
}
