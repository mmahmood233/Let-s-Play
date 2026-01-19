package com.letsplay.service;

import com.letsplay.constants.Role;
import com.letsplay.dto.ProductRequest;
import com.letsplay.dto.ProductResponse;
import com.letsplay.exception.ResourceNotFoundException;
import com.letsplay.exception.UnauthorizedException;
import com.letsplay.model.Product;
import com.letsplay.model.User;
import com.letsplay.repository.ProductRepository;
import com.letsplay.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for product management operations
 * Handles CRUD operations for products with ownership checks
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get all products
     * Public endpoint - no authentication required
     */
    public List<ProductResponse> getAllProducts() {
        logger.info("Fetching all products");
        return productRepository.findAll().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get product by ID
     * Public endpoint - no authentication required
     */
    public ProductResponse getProductById(String id) {
        logger.info("Fetching product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });

        return mapToProductResponse(product);
    }

    /**
     * Create new product
     * Authenticated users can create products
     */
    public ProductResponse createProduct(ProductRequest request, String userId) {
        logger.info("Creating product for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "id", userId);
                });

        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                userId
        );

        Product savedProduct = productRepository.save(product);
        logger.info("Product created successfully with ID: {}", savedProduct.getId());

        return mapToProductResponse(savedProduct);
    }

    /**
     * Update product
     * Only product owner or admin can update
     */
    public ProductResponse updateProduct(String id, ProductRequest request, String userId, String userRole) {
        logger.info("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });

        if (!product.getUserId().equals(userId) && !Role.ADMIN.equals(userRole)) {
            logger.warn("Unauthorized update attempt: User {} tried to update product {}", userId, id);
            throw new UnauthorizedException("You can only update your own products");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setUpdatedAt(LocalDateTime.now());

        Product updatedProduct = productRepository.save(product);
        logger.info("Product updated successfully: {}", id);

        return mapToProductResponse(updatedProduct);
    }

    /**
     * Delete product
     * Only product owner or admin can delete
     */
    public void deleteProduct(String id, String userId, String userRole) {
        logger.info("Deleting product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", id);
                    return new ResourceNotFoundException("Product", "id", id);
                });

        if (!product.getUserId().equals(userId) && !Role.ADMIN.equals(userRole)) {
            logger.warn("Unauthorized delete attempt: User {} tried to delete product {}", userId, id);
            throw new UnauthorizedException("You can only delete your own products");
        }

        productRepository.delete(product);
        logger.info("Product deleted successfully: {}", id);
    }

    /**
     * Get all products by user ID
     */
    public List<ProductResponse> getProductsByUserId(String userId) {
        logger.info("Fetching products for user: {}", userId);
        return productRepository.findByUserId(userId).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * Map Product entity to ProductResponse DTO
     * Includes owner information
     */
    private ProductResponse mapToProductResponse(Product product) {
        String ownerName = userRepository.findById(product.getUserId())
                .map(User::getName)
                .orElse("Unknown");

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getUserId(),
                ownerName,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
