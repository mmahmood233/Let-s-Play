# Let's Play API - Setup & Testing Guide

## What Was Built

A complete Spring Boot REST API with MongoDB featuring:

### ✅ Core Features
- **User Management** - Full CRUD operations with role-based access
- **Product Management** - Full CRUD operations with ownership validation
- **JWT Authentication** - Token-based authentication with BCrypt password hashing
- **Role-Based Authorization** - Admin and User roles with different permissions
- **Global Exception Handling** - No 5XX errors, all exceptions handled gracefully
- **Input Validation** - Comprehensive validation on all request DTOs
- **Rate Limiting** - 20 requests per minute per IP address
- **CORS Configuration** - Configured for cross-origin requests

### 📁 Project Structure
```
src/main/java/com/letsplay/
├── config/              # Rate limiting and web configuration
├── constants/           # Role constants
├── controller/          # REST controllers (Auth, User, Product)
├── dto/                 # Data Transfer Objects with validation
├── exception/           # Custom exceptions and global handler
├── model/               # MongoDB entities (User, Product)
├── repository/          # MongoDB repositories
├── security/            # JWT filter, security config, security utils
├── service/             # Business logic layer
└── util/                # JWT utility class
```

### 🔐 Security Features
- Passwords hashed with BCrypt (salt included automatically)
- JWT tokens with user ID and role embedded
- Sensitive data (passwords) never returned in responses
- MongoDB injection prevention through validation
- Rate limiting to prevent brute force attacks

## Prerequisites

1. **Java 17 or higher** (You have Java 24 installed)
2. **Maven 3.6+** (Already working)
3. **MongoDB** (Needs to be installed and running)

## MongoDB Installation

### Option 1: Using Homebrew (Recommended)
```bash
# Tap MongoDB repository
brew tap mongodb/brew

# Install MongoDB Community Edition
brew install mongodb-community

# Start MongoDB
brew services start mongodb-community

# Verify it's running
brew services list | grep mongodb
```

### Option 2: Using Docker
```bash
# Pull MongoDB image
docker pull mongo:latest

# Run MongoDB container
docker run -d -p 27017:27017 --name mongodb mongo:latest

# Verify it's running
docker ps | grep mongodb
```

### Option 3: Manual Download
Download from: https://www.mongodb.com/try/download/community

## Running the Application

1. **Ensure MongoDB is running** on localhost:27017

2. **Start the application:**
```bash
mvn spring-boot:run
```

Or run the JAR directly:
```bash
java -jar target/letsplay-api-1.0.0.jar
```

3. **Verify it's running:**
The application will start on `http://localhost:8080`

## API Endpoints

### Authentication (Public)
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Users (Authenticated)
- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID (Own profile or Admin)
- `PUT /api/users/{id}` - Update user (Own profile only)
- `DELETE /api/users/{id}` - Delete user (Admin only)

### Products
- `GET /api/products` - Get all products (Public)
- `GET /api/products/{id}` - Get product by ID (Public)
- `POST /api/products` - Create product (Authenticated)
- `PUT /api/products/{id}` - Update product (Owner or Admin)
- `DELETE /api/products/{id}` - Delete product (Owner or Admin)
- `GET /api/products/user/{userId}` - Get user's products (Authenticated)

## Testing Examples

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123",
    "role": "USER"
  }'
```

### 2. Register an Admin
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@example.com",
    "password": "admin123",
    "role": "ADMIN"
  }'
```

### 3. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

Response will include a JWT token. Save it for authenticated requests.

### 4. Get All Products (Public)
```bash
curl http://localhost:8080/api/products
```

### 5. Create a Product (Authenticated)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop with RTX 4080",
    "price": 1999.99
  }'
```

### 6. Get All Users (Admin Only)
```bash
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

### 7. Update User Profile
```bash
curl -X PUT http://localhost:8080/api/users/{userId} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "John Updated",
    "email": "john.new@example.com"
  }'
```

## Error Responses

All errors return consistent JSON format:
```json
{
  "timestamp": "2026-01-19T19:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users",
  "validationErrors": {
    "email": "Email must be valid",
    "password": "Password must be at least 6 characters"
  }
}
```

## Rate Limiting

- **Limit:** 20 requests per minute per IP address
- **Headers:** 
  - `X-Rate-Limit-Remaining` - Remaining requests
  - `X-Rate-Limit-Retry-After-Seconds` - Wait time if exceeded
- **Response:** 429 Too Many Requests when limit exceeded

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Server port
server.port=8080

# MongoDB connection
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=letsplay

# JWT settings
jwt.secret=your-secret-key-change-this-in-production
jwt.expiration=86400000  # 24 hours in milliseconds
```

## Clean Code Principles Applied

✅ **Single Responsibility** - Each class has one clear purpose
✅ **Thin Controllers** - Controllers only handle HTTP, business logic in services
✅ **Clear Naming** - Self-documenting method and variable names
✅ **Defensive Programming** - Null checks, validation, explicit error handling
✅ **Separation of Concerns** - Entity ≠ DTO ≠ Response
✅ **No Magic Numbers** - Constants defined in Role class
✅ **Explicit Transactions** - Clear transaction boundaries in services
✅ **Purposeful Logging** - Logs actions with context (user ID, email, etc.)
✅ **Comprehensive Comments** - Every class and public method documented

## Next Steps

1. Install and start MongoDB
2. Run the application
3. Test all endpoints using curl or Postman
4. Verify authentication and authorization work correctly
5. Test error handling with invalid inputs
6. Verify rate limiting by making rapid requests

## Troubleshooting

**MongoDB Connection Failed:**
- Ensure MongoDB is running: `brew services list | grep mongodb`
- Check connection settings in application.properties

**Port 8080 Already in Use:**
- Change port in application.properties: `server.port=8081`

**JWT Token Invalid:**
- Ensure token is included in Authorization header as: `Bearer YOUR_TOKEN`
- Check token hasn't expired (24 hour default)

**Build Errors:**
- Clean and rebuild: `mvn clean install`
- Ensure Java 17+ is being used
