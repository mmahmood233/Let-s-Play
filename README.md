# Let's Play API

A RESTful CRUD API built with Spring Boot and MongoDB, featuring user management and product management with role-based authentication.

## Features

- User Management (CRUD operations)
- Product Management (CRUD operations)
- JWT Token-based Authentication
- Role-based Authorization (Admin/User)
- Password Hashing with BCrypt
- Input Validation
- MongoDB Injection Prevention
- Comprehensive Error Handling
- CORS Configuration
- Rate Limiting

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB 4.4+

## Setup

1. Install and start MongoDB:
```bash
brew services start mongodb-community
```

2. Clone the repository and navigate to the project directory

3. Build the project:
```bash
mvn clean install
```

4. Run the application:
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and get JWT token

### Users (Authenticated)
- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user (Admin only)

### Products
- `GET /api/products` - Get all products (Public)
- `GET /api/products/{id}` - Get product by ID (Public)
- `POST /api/products` - Create product (Authenticated)
- `PUT /api/products/{id}` - Update product (Owner or Admin)
- `DELETE /api/products/{id}` - Delete product (Owner or Admin)

## Testing

Use the provided test scripts or tools like Postman/cURL to test the endpoints.

## Security

- Passwords are hashed using BCrypt
- JWT tokens for authentication
- Role-based access control
- Input validation to prevent injection attacks
- Sensitive data is not exposed in responses
