package com.letsplay.service;

import com.letsplay.constants.Role;
import com.letsplay.dto.UpdateUserRequest;
import com.letsplay.dto.UserResponse;
import com.letsplay.exception.DuplicateResourceException;
import com.letsplay.exception.ResourceNotFoundException;
import com.letsplay.exception.UnauthorizedException;
import com.letsplay.model.User;
import com.letsplay.repository.ProductRepository;
import com.letsplay.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for user management operations
 * Handles CRUD operations for users with authorization checks
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Get all users
     * Only accessible by admin users
     */
    public List<UserResponse> getAllUsers() {
        logger.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID
     * Users can only view their own profile unless they are admin
     */
    public UserResponse getUserById(String id, String requestingUserId, String requestingUserRole) {
        logger.info("Fetching user with ID: {}", id);

        if (!requestingUserId.equals(id) && !Role.ADMIN.equals(requestingUserRole)) {
            logger.warn("Unauthorized access attempt: User {} tried to access user {}", requestingUserId, id);
            throw new UnauthorizedException("You can only view your own profile");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException("User", "id", id);
                });

        return mapToUserResponse(user);
    }

    /**
     * Update user information
     * Users can only update their own profile
     */
    public UserResponse updateUser(String id, UpdateUserRequest request, String requestingUserId) {
        logger.info("Updating user with ID: {}", id);

        if (!requestingUserId.equals(id)) {
            logger.warn("Unauthorized update attempt: User {} tried to update user {}", requestingUserId, id);
            throw new UnauthorizedException("You can only update your own profile");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException("User", "id", id);
                });

        if (request.getName() != null && !request.getName().isEmpty()) {
            user.setName(request.getName());
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!user.getEmail().equals(request.getEmail()) && 
                userRepository.existsByEmail(request.getEmail())) {
                logger.warn("Update failed: Email already exists - {}", request.getEmail());
                throw new DuplicateResourceException("User", "email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        user.setUpdatedAt(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        
        logger.info("User updated successfully: {}", id);
        return mapToUserResponse(updatedUser);
    }

    /**
     * Delete user
     * Only admin can delete users, also deletes all user's products
     */
    @Transactional
    public void deleteUser(String id) {
        logger.info("Deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException("User", "id", id);
                });

        productRepository.deleteByUserId(id);
        userRepository.delete(user);
        
        logger.info("User deleted successfully: {}", id);
    }

    /**
     * Map User entity to UserResponse DTO
     * Excludes sensitive information like password
     */
    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
