#!/bin/bash

echo "=========================================="
echo "MongoDB Setup for Let's Play API"
echo "=========================================="
echo ""

# Check if Docker Desktop is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running!"
    echo ""
    echo "Please start Docker Desktop:"
    echo "1. Open Docker Desktop application"
    echo "2. Wait for it to fully start (whale icon in menu bar)"
    echo "3. Run this script again"
    echo ""
    exit 1
fi

# Check if mongodb container already exists
if docker ps -a | grep -q mongodb; then
    echo "MongoDB container already exists."
    
    # Check if it's running
    if docker ps | grep -q mongodb; then
        echo "✅ MongoDB is already running on port 27017"
    else
        echo "Starting existing MongoDB container..."
        docker start mongodb
        echo "✅ MongoDB started successfully on port 27017"
    fi
else
    echo "Creating new MongoDB container..."
    docker run -d -p 27017:27017 --name mongodb mongo:latest
    echo "✅ MongoDB started successfully on port 27017"
fi

echo ""
echo "MongoDB is ready! You can now run:"
echo "  mvn spring-boot:run"
echo ""
echo "To stop MongoDB:"
echo "  docker stop mongodb"
echo ""
echo "To remove MongoDB container:"
echo "  docker rm mongodb"
