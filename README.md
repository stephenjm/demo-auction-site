# Auction Platform - High-Traffic Real-Time Bidding System

A production-ready Spring Boot REST API implementation for a high-traffic auction platform (similar to eBay) using polyglot persistence architecture with Redis, MongoDB, and PostgreSQL.

## Table of Contents
- [Architecture Overview](#architecture-overview)
- [Technology Stack](#technology-stack)
- [Why Polyglot Persistence?](#why-polyglot-persistence)
- [Features](#features)
- [Project Structure](#project-structure)
- [Local Development Setup](#local-development-setup)
- [API Documentation](#api-documentation)
- [WebSocket Connection Guide](#webSocket-connection-guide)
- [Database Schema Overview](#database-schema-overview)
- [Environment Variables](#environment-variables)
- [Testing](#testing)

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Applications                      │
│                    (Web, Mobile, Third-party)                   │
└────────────────┬────────────────────────────────────────────────┘
                 │
                 │ REST API / WebSocket
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│              Spring Boot Application Layer                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ Controllers  │  │  Services    │  │  Security    │          │
│  │              │  │              │  │  (JWT)       │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
└────┬──────────────────┬──────────────────┬──────────────────────┘
     │                  │                  │
     ▼                  ▼                  ▼
┌─────────┐      ┌─────────────┐    ┌──────────────┐
│  Redis  │      │  MongoDB    │    │ PostgreSQL   │
│         │      │             │    │              │
│ Session │      │ Auctions    │    │ Transactions │
│ Bidding │      │ Users       │    │ Audit Logs   │
│ Caching │      │ Search      │    │ Financial    │
└─────────┘      └─────────────┘    └──────────────┘
```

### Database Strategy

**Redis** - In-Memory Data Store
- Session management with TTL
- Real-time bidding queue (Sorted Sets)
- Atomic bid validation (Lua scripts)
- Pub/Sub for WebSocket scaling
- Grace period coordination

**MongoDB** - Document Store
- Auction item documents with rich metadata
- User profiles with flexible schema
- Category-based indexing for fast search
- Embedded seller information

**PostgreSQL** - Relational Database
- Financial transactions with ACID guarantees
- Ownership transfer records
- Audit trail for compliance
- Optimistic locking for concurrency

## Technology Stack

- **Java**: 17
- **Spring Boot**: 3.2.2
- **Spring Security**: JWT authentication
- **Spring Data JPA**: PostgreSQL integration
- **Spring Data MongoDB**: MongoDB integration
- **Spring Data Redis**: Redis integration
- **Spring WebSocket**: Real-time updates
- **Lettuce**: Redis client
- **JJWT**: JWT token handling
- **Lombok**: Boilerplate reduction
- **Maven**: Build tool
- **Docker Compose**: Local development environment

## Why Polyglot Persistence?

For a high-traffic auction platform, different data access patterns require different database technologies:

### Redis Benefits
- **Sub-millisecond latency** for bid validation
- **Atomic operations** via Lua scripts prevent race conditions
- **Pub/Sub** enables horizontal scaling of WebSocket connections
- **TTL** automatically expires old sessions and data

### MongoDB Benefits
- **Flexible schema** for auction documents with varying attributes
- **Rich query language** for category/title search
- **Horizontal scalability** for read-heavy auction listings
- **Embedded documents** reduce joins (seller info in auction)

### PostgreSQL Benefits
- **ACID transactions** critical for financial records
- **Optimistic locking** prevents double-spending
- **Complex queries** for audit reports
- **Foreign keys** ensure referential integrity

## Features

### ✅ Authentication & Session Management
- JWT-based authentication with secure token generation
- Redis-backed session storage with automatic expiration
- Token blacklisting for secure logout
- Role-based access control (RBAC)

### ✅ Auction Management
- Create auctions with rich metadata (images, categories, descriptions)
- List active auctions with pagination
- Search auctions by title, category, seller
- Get real-time auction details

### ✅ Real-Time Bidding System
- **Atomic bid processing** using Redis Lua scripts
- Concurrent bid handling with race condition prevention
- Bid queue using Redis Sorted Sets (timestamp-ordered)
- Grace period handling (100ms) when timer expires
- Comprehensive bid validation:
  - Bid amount must exceed current highest
  - Auction must be active
  - Seller cannot bid on own auction
  - Valid session required

### ✅ Real-Time Updates
- WebSocket endpoints for auction-specific subscriptions
- Redis Pub/Sub for scaling across multiple app instances
- Live bid updates broadcast to all connected clients
- Auction closure notifications

### ✅ Ownership Transfer
- MongoDB: Update `currentOwner` and `winner` fields
- PostgreSQL: Complete audit trail of ownership changes
- ACID transactions for financial aspects
- Event emission for downstream processing

### ✅ Security & Validation
- Input validation on all endpoints
- Global exception handler with proper HTTP status codes
- Structured logging for bid events and closures
- Health checks for all database connections

## Project Structure

```
src/main/java/com/auction/
├── config/
│   ├── RedisConfig.java           # Redis template and serialization
│   ├── MongoConfig.java           # MongoDB configuration
│   ├── PostgresConfig.java        # PostgreSQL configuration
│   ├── WebSocketConfig.java       # WebSocket endpoints and STOMP
│   └── SecurityConfig.java        # JWT security configuration
├── controller/
│   ├── AuthController.java        # Register, login, logout
│   ├── AuctionController.java     # CRUD operations for auctions
│   ├── BidController.java         # Place bids
│   └── UserController.java        # User profile operations
├── service/
│   ├── AuthService.java           # Authentication logic
│   ├── AuctionService.java        # Auction business logic
│   ├── BidService.java            # Atomic bidding with Lua script
│   ├── RealtimeService.java       # WebSocket broadcasting
│   └── SessionService.java        # Redis session management
├── repository/
│   ├── redis/
│   │   ├── SessionRepository.java      # Session CRUD
│   │   └── BidQueueRepository.java     # Bid queue operations
│   ├── mongodb/
│   │   ├── AuctionRepository.java      # Auction documents
│   │   └── UserProfileRepository.java  # User profiles
│   └── postgres/
│       ├── TransactionRepository.java  # Financial transactions
│       └── AuditRepository.java        # Audit logs
├── model/
│   ├── dto/                       # API request/response objects
│   ├── entity/                    # MongoDB and PostgreSQL entities
│   └── redis/                     # Redis data structures
├── security/
│   ├── JwtTokenProvider.java      # JWT generation and validation
│   ├── JwtAuthenticationFilter.java # JWT filter for requests
│   └── UserDetailsServiceImpl.java  # Load user details
├── websocket/
│   ├── BidWebSocketHandler.java   # Bid update handler
│   └── AuctionUpdateHandler.java  # Auction update handler
└── exception/
    ├── GlobalExceptionHandler.java # Centralized error handling
    └── Custom exceptions
```

## Local Development Setup

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose

### 1. Clone the Repository
```bash
git clone https://github.com/stephenjm/demo-auction-site.git
cd demo-auction-site
```

### 2. Start Database Services
```bash
docker-compose up -d
```

This will start:
- Redis on `localhost:6379`
- MongoDB on `localhost:27017`
- PostgreSQL on `localhost:5432`

### 3. Build the Application
```bash
mvn clean install
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Verify Health
```bash
curl http://localhost:8080/actuator/health
```

## API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "securePassword123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "securePassword123"
}

Response:
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "john_doe",
    "email": "john@example.com",
    "roles": ["USER"]
  }
}
```

#### Logout
```http
POST /api/auth/logout
Authorization: Bearer <jwt-token>
```

### Auction Endpoints

#### Create Auction
```http
POST /api/auctions
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "title": "Vintage Camera",
  "description": "Rare 1960s film camera in excellent condition",
  "images": ["https://example.com/img1.jpg"],
  "category": "Electronics",
  "startPrice": 100.00,
  "startTime": "2024-01-15T10:00:00",
  "endTime": "2024-01-22T10:00:00"
}
```

#### List Auctions
```http
GET /api/auctions?page=0&size=20
```

#### Get Auction Details
```http
GET /api/auctions/{auctionId}
```

#### Search Auctions
```http
GET /api/auctions/search?keyword=camera&page=0&size=20
```

#### List by Category
```http
GET /api/auctions/category/Electronics?page=0&size=20
```

### Bidding Endpoints

#### Place Bid
```http
POST /api/bids
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "auctionId": "auction123",
  "amount": 150.00
}

Response:
{
  "success": true,
  "message": "Bid placed successfully",
  "data": {
    "bidId": "bid456",
    "auctionId": "auction123",
    "userId": "user789",
    "username": "john_doe",
    "amount": 150.00,
    "timestamp": "2024-01-15T14:30:00",
    "accepted": true,
    "message": "Bid placed successfully"
  }
}
```

### User Endpoints

#### Get Current User
```http
GET /api/users/me
Authorization: Bearer <jwt-token>
```

## WebSocket Connection Guide

### Connect to WebSocket
```javascript
const socket = new SockJS('http://localhost:8080/ws/auction');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to specific auction updates
    stompClient.subscribe('/topic/auction/auction123', function(message) {
        const bid = JSON.parse(message.body);
        console.log('New bid:', bid);
        // Update UI with new bid information
    });
});
```

### Real-Time Bid Updates
When a bid is placed, all connected clients subscribed to that auction receive:
```json
{
  "auctionId": "auction123",
  "userId": "user789",
  "username": "john_doe",
  "amount": 150.00,
  "timestamp": "2024-01-15T14:30:00",
  "score": 1705329000000
}
```

## Database Schema Overview

### Redis Data Structures

**Sessions** (Hash)
```
Key: Session:{sessionId}
Fields: {userId, username, roles, token, createdAt, ttl}
TTL: 24 hours
```

**Bid Queue** (Sorted Set)
```
Key: bid:queue:{auctionId}
Score: timestamp (milliseconds)
Value: JSON bid object
```

**Current Bid** (String)
```
Key: auction:{auctionId}
Value: current highest bid amount
```

### MongoDB Collections

**auctions**
```javascript
{
  "_id": "auction123",
  "title": "Vintage Camera",
  "description": "...",
  "images": ["url1", "url2"],
  "category": "Electronics",
  "startPrice": 100.00,
  "currentBid": 150.00,
  "bidCount": 5,
  "seller": {
    "userId": "user123",
    "username": "seller_name",
    "rating": 4.5
  },
  "currentOwner": "user123",
  "winner": null,
  "startTime": ISODate("2024-01-15T10:00:00Z"),
  "endTime": ISODate("2024-01-22T10:00:00Z"),
  "status": "ACTIVE"
}
```

**user_profiles**
```javascript
{
  "_id": "user123",
  "username": "john_doe",
  "email": "john@example.com",
  "passwordHash": "...",
  "firstName": "John",
  "lastName": "Doe",
  "rating": 4.5,
  "totalRatings": 10,
  "roles": ["USER"],
  "createdAt": ISODate("2024-01-01T00:00:00Z"),
  "lastLoginAt": ISODate("2024-01-15T14:00:00Z"),
  "active": true
}
```

### PostgreSQL Tables

**transactions**
```sql
CREATE TABLE transactions (
  id BIGSERIAL PRIMARY KEY,
  auction_id VARCHAR(255) NOT NULL,
  user_id VARCHAR(255) NOT NULL,
  seller_id VARCHAR(255) NOT NULL,
  amount DECIMAL(19,2) NOT NULL,
  type VARCHAR(50) NOT NULL,
  status VARCHAR(50) NOT NULL,
  timestamp TIMESTAMP NOT NULL,
  version BIGINT, -- For optimistic locking
  payment_reference VARCHAR(255)
);

CREATE INDEX idx_user_id ON transactions(user_id);
CREATE INDEX idx_auction_id ON transactions(auction_id);
CREATE INDEX idx_timestamp ON transactions(timestamp);
```

**audit_logs**
```sql
CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY,
  entity_type VARCHAR(50) NOT NULL,
  entity_id VARCHAR(255) NOT NULL,
  action VARCHAR(100) NOT NULL,
  user_id VARCHAR(255),
  details TEXT,
  timestamp TIMESTAMP NOT NULL,
  ip_address VARCHAR(50)
);

CREATE INDEX idx_entity_id ON audit_logs(entity_id);
CREATE INDEX idx_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_action ON audit_logs(action);
```

## Environment Variables

Create a `.env` file or set environment variables:

```bash
# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# MongoDB Configuration
MONGODB_URI=mongodb://localhost:27017/auction_db

# PostgreSQL Configuration
POSTGRES_URL=jdbc:postgresql://localhost:5432/auction_db
POSTGRES_USER=auction_user
POSTGRES_PASSWORD=auction_pass

# JWT Configuration
JWT_SECRET=your-secret-key-change-in-production-must-be-at-least-256-bits
```

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=BidServiceTest
```

### Test Coverage
The test suite includes:
- ✅ Unit tests for atomic bid logic
- ✅ JWT authentication and token validation
- ✅ Auction service operations
- ✅ User registration and login
- ✅ Exception handling

## Key Implementation Details

### Atomic Bid Processing with Lua Script
The bid acceptance logic uses a Lua script to ensure atomicity:
1. Check auction end time (with grace period)
2. Validate bid amount > current highest
3. Update current bid if valid
4. Add to sorted set (bid queue)
5. Publish to Pub/Sub channel

All operations execute atomically in Redis, preventing race conditions.

### Concurrency Handling
- Redis Lua scripts for atomic operations
- Optimistic locking in PostgreSQL (version field)
- MongoDB transactions for ownership updates

### Real-Time Architecture
- Spring Boot instances subscribe to Redis Pub/Sub
- WebSocket connections maintained per instance
- When bid published to Redis, all instances receive it
- Each instance broadcasts to its WebSocket clients
- Enables horizontal scaling

## Production Considerations

### Security
- Change `JWT_SECRET` to a strong, unique value
- Use HTTPS in production
- Enable rate limiting
- Implement request throttling
- Use strong database passwords

### Performance
- Add Redis cluster for high availability
- MongoDB replica set for redundancy
- PostgreSQL connection pooling
- CDN for static assets
- Implement caching strategies

### Monitoring
- Enable Spring Boot Actuator metrics
- Set up application logging
- Monitor database connections
- Track bid processing latency

## License

Apache License 2.0

## Contributing

Contributions are welcome! Please open an issue or submit a pull request.

---

**Built with ❤️ using Spring Boot, Redis, MongoDB, and PostgreSQL**
