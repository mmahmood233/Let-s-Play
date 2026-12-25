# Let's Play API

A RESTful CRUD API built with Spring Boot and MongoDB, featuring user management and product management with role-based authentication.

## Features

- User Management (CRUD operations)
- Product Management (CRUD operations)
- JWT Token-based Authentication
- Role-based Authorization (Admin/User)
- Password Hashing with BCrypt
- Input Validation
- Error Handling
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

2. Clone the repository:
```bash
git clone https://github.com/mmahmood233/Let-s-Play.git
cd Let-s-Play
```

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

Import `LetsPlay_API_Tests.postman_collection.json` into Postman, or follow [TESTING_INSTRUCTIONS.md](TESTING_INSTRUCTIONS.md). There are no automated tests yet.

## Security

- Passwords are hashed using BCrypt
- JWT tokens for authentication
- Role-based access control
- Input validation
- Passwords are left out of responses

Set your own `jwt.secret` in `src/main/resources/application.properties` before you run this anywhere but your own computer.
