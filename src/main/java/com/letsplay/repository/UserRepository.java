package com.letsplay.repository;

import com.letsplay.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity
 * Provides database access methods for User operations
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Find user by email address
     * Used for authentication and duplicate email checking
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists by email
     * Used for validation during registration
     */
    boolean existsByEmail(String email);
}
