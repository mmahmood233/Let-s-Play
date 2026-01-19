# Let's Play API - Audit Test Cases

This document provides comprehensive test cases for all audit requirements.

## Table of Contents
1. [Functional Tests](#functional-tests)
2. [Security Tests](#security-tests)
3. [Code Quality Verification](#code-quality-verification)

---

## Functional Tests

### 1. Application Startup and API Access

**Test Case 1.1: Application Runs Successfully**
```bash
# Start the application
mvn spring-boot:run

# Expected: Application starts on port 8080 without errors
# Look for: "Started LetsPlayApplication" in console
```

**Test Case 1.2: API Responds to Requests**
```bash
# Test health check (public endpoint)
curl http://localhost:8080/api/products

# Expected: HTTP 200, returns [] or list of products
```

---

### 2. CRUD Operations - Users

#### 2.1 Create User (Register)
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "role": "USER"
  }'

# Expected: HTTP 201
# Response includes: token, id, name, email, role
# Password should NOT be in response
```

#### 2.2 Read User (Get by ID)
```bash
# First, save the token and userId from registration
TOKEN="your_token_here"
USER_ID="your_user_id_here"

curl http://localhost:8080/api/users/$USER_ID \
  -H "Authorization: Bearer $TOKEN"

# Expected: HTTP 200
# Response includes: id, name, email, role, createdAt, updatedAt
# Password should NOT be in response
```

#### 2.3 Read All Users (Admin Only)
```bash
# Register an admin user first
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@example.com",
    "password": "admin123",
    "role": "ADMIN"
  }'

# Save admin token
ADMIN_TOKEN="admin_token_here"

# Get all users
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Expected: HTTP 200, returns array of all users
```

#### 2.4 Update User
```bash
curl -X PUT http://localhost:8080/api/users/$USER_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "John Updated",
    "email": "john.new@example.com"
  }'

# Expected: HTTP 200
# Response shows updated name and email
```

#### 2.5 Delete User (Admin Only)
```bash
curl -X DELETE http://localhost:8080/api/users/$USER_ID \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Expected: HTTP 204 (No Content)
```

---

### 3. CRUD Operations - Products

#### 3.1 Create Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop with RTX 4080",
    "price": 1999.99
  }'

# Expected: HTTP 201
# Response includes: id, name, description, price, userId, ownerName, timestamps
```

#### 3.2 Read All Products (Public - No Auth Required)
```bash
curl http://localhost:8080/api/products

# Expected: HTTP 200
# Returns array of all products
# Should work WITHOUT authentication
```

#### 3.3 Read Product by ID (Public)
```bash
PRODUCT_ID="product_id_here"

curl http://localhost:8080/api/products/$PRODUCT_ID

# Expected: HTTP 200
# Returns single product details
# Should work WITHOUT authentication
```

#### 3.4 Update Product (Owner or Admin Only)
```bash
curl -X PUT http://localhost:8080/api/products/$PRODUCT_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Gaming Laptop Pro",
    "description": "Updated description with more features",
    "price": 2199.99
  }'

# Expected: HTTP 200
# Response shows updated product details
```

#### 3.5 Delete Product (Owner or Admin Only)
```bash
curl -X DELETE http://localhost:8080/api/products/$PRODUCT_ID \
  -H "Authorization: Bearer $TOKEN"

# Expected: HTTP 204 (No Content)
```

#### 3.6 Get Products by User
```bash
curl http://localhost:8080/api/products/user/$USER_ID

# Expected: HTTP 200
# Returns array of products owned by that user
```

---

### 4. Authentication Tests

#### 4.1 Login with Valid Credentials
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'

# Expected: HTTP 200
# Response includes: token, id, name, email, role
```

#### 4.2 Login with Invalid Credentials
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "wrongpassword"
  }'

# Expected: HTTP 401 (Unauthorized)
# Error message: "Invalid email or password"
```

#### 4.3 Access Protected Endpoint Without Token
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Product",
    "description": "Test description",
    "price": 99.99
  }'

# Expected: HTTP 401 or 403
# Should be denied access
```

#### 4.4 Access Protected Endpoint With Invalid Token
```bash
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer invalid_token_here"

# Expected: HTTP 401 or 403
# Should be denied access
```

---

### 5. Authorization Tests (Role-Based Access)

#### 5.1 Regular User Cannot Access Admin Endpoints
```bash
# Try to get all users with regular user token
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $USER_TOKEN"

# Expected: HTTP 403 (Forbidden)
# Error message about insufficient permissions
```

#### 5.2 Regular User Cannot Delete Other Users
```bash
curl -X DELETE http://localhost:8080/api/users/$OTHER_USER_ID \
  -H "Authorization: Bearer $USER_TOKEN"

# Expected: HTTP 403 (Forbidden)
```

#### 5.3 User Can Only Update Own Profile
```bash
# Try to update another user's profile
curl -X PUT http://localhost:8080/api/users/$OTHER_USER_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $USER_TOKEN" \
  -d '{
    "name": "Hacker"
  }'

# Expected: HTTP 403 (Forbidden)
# Error message: "You can only update your own profile"
```

#### 5.4 User Can Only Update/Delete Own Products
```bash
# Try to update another user's product
curl -X PUT http://localhost:8080/api/products/$OTHER_USER_PRODUCT_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $USER_TOKEN" \
  -d '{
    "name": "Hacked Product",
    "description": "Test",
    "price": 1.00
  }'

# Expected: HTTP 403 (Forbidden)
# Error message: "You can only update your own products"
```

#### 5.5 Admin Can Access All Endpoints
```bash
# Admin can get all users
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Expected: HTTP 200

# Admin can delete any user
curl -X DELETE http://localhost:8080/api/users/$USER_ID \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Expected: HTTP 204

# Admin can update any product
curl -X PUT http://localhost:8080/api/products/$PRODUCT_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "name": "Admin Updated",
    "description": "Updated by admin",
    "price": 999.99
  }'

# Expected: HTTP 200
```

---

### 6. Exception Handling Tests

#### 6.1 Update Non-Existing User
```bash
curl -X PUT http://localhost:8080/api/users/nonexistent123 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Test"
  }'

# Expected: HTTP 404 (Not Found)
# Response format:
# {
#   "timestamp": "...",
#   "status": 404,
#   "error": "Not Found",
#   "message": "User not found with id: nonexistent123",
#   "path": "/api/users/nonexistent123"
# }
```

#### 6.2 Get Non-Existing Product
```bash
curl http://localhost:8080/api/products/nonexistent123

# Expected: HTTP 404 (Not Found)
# Error message: "Product not found with id: nonexistent123"
```

#### 6.3 Register with Duplicate Email
```bash
# Register first user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "User One",
    "email": "duplicate@example.com",
    "password": "password123",
    "role": "USER"
  }'

# Try to register again with same email
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "User Two",
    "email": "duplicate@example.com",
    "password": "password456",
    "role": "USER"
  }'

# Expected: HTTP 409 (Conflict)
# Error message: "User already exists with email: duplicate@example.com"
```

#### 6.4 Validation Errors - Invalid Input
```bash
# Missing required fields
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "",
    "email": "invalid-email",
    "password": "123"
  }'

# Expected: HTTP 400 (Bad Request)
# Response includes validation errors:
# {
#   "timestamp": "...",
#   "status": 400,
#   "error": "Validation Failed",
#   "message": "Input validation failed",
#   "path": "/api/auth/register",
#   "validationErrors": {
#     "name": "Name is required",
#     "email": "Email must be valid",
#     "password": "Password must be at least 6 characters"
#   }
# }
```

#### 6.5 Invalid Product Data
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "A",
    "description": "Short",
    "price": -10
  }'

# Expected: HTTP 400 (Bad Request)
# Validation errors for:
# - name: must be between 2 and 100 characters
# - description: must be between 10 and 500 characters
# - price: must be greater than 0
```

#### 6.6 Delete Non-Existing Resource
```bash
curl -X DELETE http://localhost:8080/api/products/nonexistent123 \
  -H "Authorization: Bearer $TOKEN"

# Expected: HTTP 404 (Not Found)
```

---

### 7. Public Endpoint Access Test

#### 7.1 GET Products Without Authentication
```bash
# Should work without any Authorization header
curl http://localhost:8080/api/products

# Expected: HTTP 200
# Returns list of products
# Confirms public access is working
```

#### 7.2 GET Product by ID Without Authentication
```bash
curl http://localhost:8080/api/products/$PRODUCT_ID

# Expected: HTTP 200
# Returns product details
# Confirms public access is working
```

#### 7.3 POST Product Without Authentication (Should Fail)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test",
    "description": "Test description here",
    "price": 99.99
  }'

# Expected: HTTP 401 or 403
# Should be denied - only GET is public
```

---

## Security Tests

### 1. Password Hashing Verification

**Test Case S1: Check Database for Hashed Passwords**

Connect to MongoDB and verify passwords are hashed:
```bash
# Connect to MongoDB
docker exec -it mongodb mongosh

# In MongoDB shell:
use letsplay
db.users.find().pretty()

# Expected: 
# - password field should contain bcrypt hash (starts with $2a$ or $2b$)
# - password should NOT be plain text
# - Example: "$2a$10$abcd1234..."
```

**Test Case S2: Verify Password Not in API Response**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Security Test",
    "email": "security@test.com",
    "password": "mypassword123",
    "role": "USER"
  }'

# Expected:
# - Response should NOT contain "password" field
# - Only includes: token, id, name, email, role
```

---

### 2. Input Validation

**Test Case S3: Email Validation**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "not-an-email",
    "password": "password123",
    "role": "USER"
  }'

# Expected: HTTP 400
# Validation error: "Email must be valid"
```

**Test Case S4: Required Fields Validation**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@test.com"
  }'

# Expected: HTTP 400
# Validation errors for missing name and password
```

**Test Case S5: Size Constraints**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "A",
    "email": "test@test.com",
    "password": "12345",
    "role": "USER"
  }'

# Expected: HTTP 400
# Validation errors:
# - name: must be between 2 and 50 characters
# - password: must be at least 6 characters
```

---

### 3. MongoDB Injection Prevention

**Test Case S6: SQL/NoSQL Injection Attempts**
```bash
# Try injection in email field
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com\" OR \"1\"=\"1",
    "password": "anything"
  }'

# Expected: HTTP 401
# Should fail authentication, not execute injection

# Try injection in product search
curl "http://localhost:8080/api/products/{\$ne:null}"

# Expected: HTTP 404 or 400
# Should not execute MongoDB query injection
```

---

### 4. Sensitive Information Protection

**Test Case S7: User Endpoints Don't Expose Passwords**
```bash
# Get user by ID
curl http://localhost:8080/api/users/$USER_ID \
  -H "Authorization: Bearer $TOKEN"

# Get all users (admin)
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Expected for both:
# - Response should NOT contain password field
# - Only safe fields: id, name, email, role, timestamps
```

---

### 5. HTTPS Configuration

**Test Case S8: Check Application Configuration**

Check `application.properties`:
```properties
# Should have HTTPS configuration or note about production deployment
# For development, HTTP is acceptable
# For production, should use HTTPS
```

**Note:** HTTPS is typically configured at deployment level (reverse proxy, load balancer) rather than in Spring Boot directly for production environments.

---

## Code Quality Verification

### 1. Data Class Annotations

**File to Check:** `src/main/java/com/letsplay/model/User.java`

```java
@Document(collection = "users")  // ✓ Correct
public class User {
    
    @Id  // ✓ Correct - marks MongoDB primary key
    private String id;
    
    @Indexed(unique = true)  // ✓ Correct - creates unique index
    private String email;
    
    // Other fields...
}
```

**File to Check:** `src/main/java/com/letsplay/model/Product.java`

```java
@Document(collection = "products")  // ✓ Correct
public class Product {
    
    @Id  // ✓ Correct
    private String id;
    
    // Other fields...
}
```

**Verification Checklist:**
- [ ] `@Document` annotation present on entity classes
- [ ] `collection` attribute specifies collection name
- [ ] `@Id` annotation on id field
- [ ] `@Indexed` used where appropriate (e.g., unique email)

---

### 2. Controller Annotations

**File to Check:** `src/main/java/com/letsplay/controller/AuthController.java`

```java
@RestController  // ✓ Correct - marks as REST controller
@RequestMapping("/api/auth")  // ✓ Correct - base path
public class AuthController {
    
    @PostMapping("/register")  // ✓ Correct - POST endpoint
    public ResponseEntity<AuthResponse> register(...) { }
    
    @PostMapping("/login")  // ✓ Correct - POST endpoint
    public ResponseEntity<AuthResponse> login(...) { }
}
```

**File to Check:** `src/main/java/com/letsplay/controller/UserController.java`

```java
@RestController  // ✓ Correct
@RequestMapping("/api/users")  // ✓ Correct
public class UserController {
    
    @GetMapping  // ✓ Correct - GET all
    public ResponseEntity<List<UserResponse>> getAllUsers() { }
    
    @GetMapping("/{id}")  // ✓ Correct - GET by ID
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) { }
    
    @PutMapping("/{id}")  // ✓ Correct - UPDATE
    public ResponseEntity<UserResponse> updateUser(...) { }
    
    @DeleteMapping("/{id}")  // ✓ Correct - DELETE
    public ResponseEntity<Void> deleteUser(@PathVariable String id) { }
}
```

**File to Check:** `src/main/java/com/letsplay/controller/ProductController.java`

```java
@RestController  // ✓ Correct
@RequestMapping("/api/products")  // ✓ Correct
public class ProductController {
    
    @GetMapping  // ✓ Correct
    @PostMapping  // ✓ Correct
    @PutMapping("/{id}")  // ✓ Correct
    @DeleteMapping("/{id}")  // ✓ Correct
    @GetMapping("/{id}")  // ✓ Correct
    @GetMapping("/user/{userId}")  // ✓ Correct
}
```

**Verification Checklist:**
- [ ] `@RestController` on all controller classes
- [ ] `@RequestMapping` defines base path
- [ ] `@GetMapping` for GET requests
- [ ] `@PostMapping` for POST requests
- [ ] `@PutMapping` for PUT requests
- [ ] `@DeleteMapping` for DELETE requests
- [ ] `@PathVariable` for URL parameters
- [ ] `@RequestBody` for request body
- [ ] `@RequestHeader` for headers

---

### 3. Dependency Injection

**Note:** This project uses **Constructor Injection** (recommended best practice) instead of `@Autowired` field injection.

**Example from Controllers:**
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    
    // Constructor injection - better than @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
}
```

**Example from Services:**
```java
@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    // Constructor injection
    public AuthService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder, 
                      JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
}
```

**Verification Checklist:**
- [ ] Dependencies injected via constructor (preferred)
- [ ] All dependencies marked as `final`
- [ ] No `@Autowired` on fields (constructor injection is better)
- [ ] Services annotated with `@Service`
- [ ] Repositories annotated with `@Repository`
- [ ] Components annotated with `@Component`

---

### 4. Security Annotations

**File to Check:** `src/main/java/com/letsplay/security/SecurityConfig.java`

```java
@Configuration  // ✓ Correct
@EnableWebSecurity  // ✓ Correct - enables Spring Security
@EnableMethodSecurity  // ✓ Correct - enables method-level security
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()  // ✓ Public endpoints
                .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()  // ✓ Public GET
                .anyRequest().authenticated()  // ✓ Others require auth
            );
    }
}
```

**File to Check:** `src/main/java/com/letsplay/controller/UserController.java`

```java
@GetMapping
@PreAuthorize("hasRole('ADMIN')")  // ✓ Correct - admin only
public ResponseEntity<List<UserResponse>> getAllUsers() { }

@DeleteMapping("/{id}")
@PreAuthorize("hasRole('ADMIN')")  // ✓ Correct - admin only
public ResponseEntity<Void> deleteUser(@PathVariable String id) { }
```

**Verification Checklist:**
- [ ] `@EnableWebSecurity` present
- [ ] `@EnableMethodSecurity` present
- [ ] `@PreAuthorize` used for role-based access
- [ ] Public endpoints configured with `.permitAll()`
- [ ] Protected endpoints require authentication
- [ ] Role checks use `hasRole('ROLE_NAME')`

---

### 5. Validation Annotations

**File to Check:** `src/main/java/com/letsplay/dto/RegisterRequest.java`

```java
public class RegisterRequest {
    
    @NotBlank(message = "Name is required")  // ✓ Correct
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")  // ✓ Correct
    private String name;
    
    @NotBlank(message = "Email is required")  // ✓ Correct
    @Email(message = "Email must be valid")  // ✓ Correct
    private String email;
    
    @NotBlank(message = "Password is required")  // ✓ Correct
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")  // ✓ Correct
    private String password;
}
```

**File to Check:** `src/main/java/com/letsplay/dto/ProductRequest.java`

```java
public class ProductRequest {
    
    @NotBlank(message = "Product name is required")  // ✓ Correct
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")  // ✓ Correct
    private String name;
    
    @NotBlank(message = "Description is required")  // ✓ Correct
    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")  // ✓ Correct
    private String description;
    
    @NotNull(message = "Price is required")  // ✓ Correct
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")  // ✓ Correct
    private Double price;
}
```

**Verification Checklist:**
- [ ] `@NotNull` for required fields
- [ ] `@NotBlank` for required strings
- [ ] `@Size` for length constraints
- [ ] `@Email` for email validation
- [ ] `@DecimalMin`/`@DecimalMax` for number ranges
- [ ] `@Valid` in controller methods to trigger validation
- [ ] Custom error messages provided

---

## Summary Checklist

### Functional Requirements
- [ ] Application starts successfully
- [ ] All User CRUD operations work
- [ ] All Product CRUD operations work
- [ ] Authentication (register/login) works
- [ ] Authorization (role-based) works correctly
- [ ] Exception handling returns proper HTTP codes
- [ ] GET Products accessible without authentication

### Security Requirements
- [ ] Passwords are hashed (BCrypt)
- [ ] Input validation implemented
- [ ] Sensitive data not exposed in responses
- [ ] MongoDB injection prevented
- [ ] HTTPS ready for production

### Code Quality
- [ ] `@Document`, `@Id` annotations correct
- [ ] Controller annotations correct
- [ ] Dependency injection implemented
- [ ] Security annotations correct
- [ ] Validation annotations present

---

## Expected Results Summary

| Test Category | Expected Behavior |
|--------------|-------------------|
| User Registration | HTTP 201, returns token and user info (no password) |
| User Login | HTTP 200, returns token and user info |
| Get All Users | HTTP 200 (admin), HTTP 403 (regular user) |
| Update Own Profile | HTTP 200 |
| Update Other's Profile | HTTP 403 |
| Delete User | HTTP 204 (admin only) |
| Create Product | HTTP 201 (authenticated) |
| Get Products | HTTP 200 (public, no auth needed) |
| Update Own Product | HTTP 200 |
| Update Other's Product | HTTP 403 |
| Delete Product | HTTP 204 (owner or admin) |
| Invalid Credentials | HTTP 401 |
| Missing Required Fields | HTTP 400 with validation errors |
| Duplicate Email | HTTP 409 |
| Resource Not Found | HTTP 404 |
| No 5XX Errors | All errors handled, return 4XX codes |

---

## Notes for Auditors

1. **MongoDB Connection**: Ensure MongoDB is running before testing
2. **Token Expiration**: Tokens expire after 24 hours (configurable)
3. **Rate Limiting**: 20 requests per minute per IP
4. **Clean Code**: Project follows Single Responsibility, clear naming, defensive programming
5. **No Lombok in Final**: Explicit getters/setters for compatibility
6. **Constructor Injection**: Preferred over @Autowired field injection
