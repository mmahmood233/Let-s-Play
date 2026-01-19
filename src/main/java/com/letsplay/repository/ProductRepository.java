package com.letsplay.repository;

import com.letsplay.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Product entity
 * Provides database access methods for Product operations
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     * Find all products owned by a specific user
     * Used to get user's product list
     */
    List<Product> findByUserId(String userId);

    /**
     * Delete all products owned by a specific user
     * Used when a user is deleted
     */
    void deleteByUserId(String userId);
}
