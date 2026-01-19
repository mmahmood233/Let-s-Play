package com.letsplay.controller;

import com.letsplay.dto.UpdateUserRequest;
import com.letsplay.dto.UserResponse;
import com.letsplay.security.SecurityUtil;
import com.letsplay.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for user management endpoints
 * Handles CRUD operations for users with role-based access control
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final SecurityUtil securityUtil;

    public UserController(UserService userService, SecurityUtil securityUtil) {
        this.userService = userService;
        this.securityUtil = securityUtil;
    }

    /**
     * Get all users
     * Only accessible by admin users
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        logger.info("GET /api/users - Fetching all users");
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Get user by ID
     * Users can view their own profile, admins can view any profile
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable String id,
            @RequestHeader("Authorization") String token) {
        
        logger.info("GET /api/users/{} - Fetching user", id);
        String userId = securityUtil.getCurrentUserId(token);
        String userRole = securityUtil.getCurrentUserRole();
        
        UserResponse user = userService.getUserById(id, userId, userRole);
        return ResponseEntity.ok(user);
    }

    /**
     * Update user
     * Users can only update their own profile
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request,
            @RequestHeader("Authorization") String token) {
        
        logger.info("PUT /api/users/{} - Updating user", id);
        String userId = securityUtil.getCurrentUserId(token);
        
        UserResponse user = userService.updateUser(id, request, userId);
        return ResponseEntity.ok(user);
    }

    /**
     * Delete user
     * Only accessible by admin users
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        logger.info("DELETE /api/users/{} - Deleting user", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
