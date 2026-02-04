#!/bin/bash

# Auction Platform Quick Start Script

echo "==================================="
echo "Auction Platform - Quick Start"
echo "==================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Error: Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "✓ Docker is running"
echo ""

# Start database services
echo "Starting database services (Redis, MongoDB, PostgreSQL)..."
docker-compose up -d

echo ""
echo "Waiting for databases to be ready..."
sleep 10

# Check database health
echo "Checking database health..."

# Check Redis
if docker-compose exec -T redis redis-cli ping | grep -q PONG; then
    echo "✓ Redis is ready"
else
    echo "⚠ Redis not responding"
fi

# Check MongoDB
if docker-compose exec -T mongodb mongosh --quiet --eval "db.runCommand('ping').ok" auction_db 2>/dev/null | grep -q 1; then
    echo "✓ MongoDB is ready"
else
    echo "⚠ MongoDB not responding (may still be initializing)"
fi

# Check PostgreSQL
if docker-compose exec -T postgres pg_isready -U auction_user -d auction_db | grep -q "accepting connections"; then
    echo "✓ PostgreSQL is ready"
else
    echo "⚠ PostgreSQL not responding"
fi

echo ""
echo "==================================="
echo "Database services are starting!"
echo "==================================="
echo ""
echo "You can now run the application:"
echo "  mvn spring-boot:run"
echo ""
echo "Or build and run the JAR:"
echo "  mvn clean package -DskipTests"
echo "  java -jar target/auction-platform-1.0.0.jar"
echo ""
echo "The application will be available at:"
echo "  http://localhost:8080"
echo ""
echo "Health check:"
echo "  http://localhost:8080/actuator/health"
echo ""
echo "To stop the databases:"
echo "  docker-compose down"
echo ""
