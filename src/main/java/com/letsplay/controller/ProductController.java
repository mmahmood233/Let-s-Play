package com.letsplay.controller;

import com.letsplay.dto.ProductRequest;
import com.letsplay.dto.ProductResponse;
import com.letsplay.security.SecurityUtil;
import com.letsplay.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for product management endpoints
 * Handles CRUD operations for products
 * GET endpoints are public, others require authentication
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;
    private final SecurityUtil securityUtil;

    public ProductController(ProductService productService, SecurityUtil securityUtil) {
        this.productService = productService;
        this.securityUtil = securityUtil;
    }

    /**
     * Get all products
     * Public endpoint - no authentication required
     */
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        logger.info("GET /api/products - Fetching all products");
        List<ProductResponse> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Get product by ID
     * Public endpoint - no authentication required
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable String id) {
        logger.info("GET /api/products/{} - Fetching product", id);
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Create new product
     * Requires authentication
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String token) {
        
        logger.info("POST /api/products - Creating new product");
        String userId = securityUtil.getCurrentUserId(token);
        
        ProductResponse product = productService.createProduct(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    /**
     * Update product
     * Only product owner or admin can update
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String token) {
        
        logger.info("PUT /api/products/{} - Updating product", id);
        String userId = securityUtil.getCurrentUserId(token);
        String userRole = securityUtil.getCurrentUserRole();
        
        ProductResponse product = productService.updateProduct(id, request, userId, userRole);
        return ResponseEntity.ok(product);
    }

    /**
     * Delete product
     * Only product owner or admin can delete
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable String id,
            @RequestHeader("Authorization") String token) {
        
        logger.info("DELETE /api/products/{} - Deleting product", id);
        String userId = securityUtil.getCurrentUserId(token);
        String userRole = securityUtil.getCurrentUserRole();
        
        productService.deleteProduct(id, userId, userRole);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get products by user ID
     * Requires authentication
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProductResponse>> getProductsByUserId(@PathVariable String userId) {
        logger.info("GET /api/products/user/{} - Fetching user's products", userId);
        List<ProductResponse> products = productService.getProductsByUserId(userId);
        return ResponseEntity.ok(products);
    }
}
