# Quick Start Guide

## Current Issues Fixed:
✅ Port 8080 freed (killed conflicting processes)
❌ MongoDB needs to be started

## Start MongoDB (Choose ONE option):

### Option 1: Using Docker (Recommended - Easiest)

1. **Start Docker Desktop** (if not already running)
   - Open Docker Desktop application from Applications
   - Wait for the whale icon to appear in your menu bar

2. **Run the MongoDB script:**
   ```bash
   ./start-mongodb.sh
   ```

### Option 2: Using Homebrew (Requires Command Line Tools Update)

You need to update Xcode Command Line Tools first:

```bash
# Update Command Line Tools
sudo rm -rf /Library/Developer/CommandLineTools
sudo xcode-select --install

# Then install MongoDB
brew install mongodb-community
brew services start mongodb-community
```

### Option 3: Manual Docker Command

If you prefer to run Docker manually:

```bash
# Start Docker Desktop first, then:
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

## Run the Application

Once MongoDB is running:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Test the API

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "password123",
    "role": "USER"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

Save the token from the response!

### 3. Create a Product (use your token)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "name": "Test Product",
    "description": "This is a test product with a longer description",
    "price": 99.99
  }'
```

### 4. Get All Products (Public - no auth needed)
```bash
curl http://localhost:8080/api/products
```

## Troubleshooting

**"Port 8080 already in use"**
```bash
# Kill processes on port 8080
lsof -ti:8080 | xargs kill -9
```

**"Connection refused to MongoDB"**
- Ensure Docker Desktop is running
- Run: `docker ps` to verify mongodb container is running
- If not running: `docker start mongodb`

**"Docker daemon not running"**
- Open Docker Desktop application
- Wait for it to fully start (whale icon in menu bar)

## Stop Everything

```bash
# Stop the Spring Boot app: Ctrl+C in the terminal

# Stop MongoDB
docker stop mongodb

# Remove MongoDB container (if you want to start fresh)
docker rm mongodb
```
