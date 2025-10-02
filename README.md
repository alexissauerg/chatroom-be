# Chatroom Application

Spring Boot 3.3.5 chatroom application with JWT authentication and WebSocket support.

## Features

- User registration and login with JWT authentication
- WebSocket-based real-time chat functionality
- HTTP endpoints for sending messages and fetching chat history
- PostgreSQL database for storing users and messages
- Swagger UI for API documentation
- Comprehensive test coverage

## Technologies

- Spring Boot 3.3.5
- Spring Security with JWT
- Spring WebSocket with STOMP
- Spring Data JPA
- PostgreSQL
- Lombok
- Gradle
- SpringDoc OpenAPI (Swagger)
- JUnit 5 and Mockito

## Prerequisites

- JDK 17 or higher
- PostgreSQL running on localhost:5432
- Gradle (or use the included Gradle wrapper)

## Running the Application

1. Start PostgreSQL:
```bash
# On Linux/Mac
sudo systemctl start postgresql  # or brew services start postgresql

# Or use Docker
docker run --name postgres-chatroom -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=chatroom -p 5432:5432 -d postgres:16-alpine
```

2. Run the application:
```
./gradlew bootRun
```

The application will start on http://localhost:8080

## API Documentation

Access Swagger UI at: http://localhost:8080/swagger-ui.html

## API Endpoints

### Authentication

- POST /api/auth/register - Register a new user
- POST /api/auth/login - Login and receive JWT token

### Chat

- POST /api/chat/messages - Send a message (requires authentication)
- GET /api/chat/messages?limit=50 - Get recent messages (requires authentication)

### WebSocket

Connect to WebSocket endpoint: ws://localhost:8080/ws

Subscribe to messages: /topic/messages

## Running Tests

Execute all tests:
```
./gradlew test
```

## Example Usage

1. Register a user:
```
POST /api/auth/register
{
  "username": "john",
  "password": "password123"
}
```

2. Login:
```
POST /api/auth/login
{
  "username": "john",
  "password": "password123"
}
```

3. Send a message (with JWT token):
```
POST /api/chat/messages
Authorization: Bearer <token>
{
  "content": "Hello everyone!"
}
```

4. Get recent messages:
```
GET /api/chat/messages?limit=50
Authorization: Bearer <token>
```

## Database Schema

### Users Table
- id: Long (auto-generated)
- username: String (unique)
- password: String (BCrypt hashed)

### Messages Table
- id: Long (auto-generated)
- date: Instant (timestamp)
- username: String (username reference)
- content: String

## Security

- Passwords are hashed using BCrypt
- JWT tokens expire after 24 hours
- All chat endpoints require authentication
- CORS is configured for WebSocket connections

## Configuration

Edit application.properties to customize:
- PostgreSQL connection string
- JWT secret and expiration
- Server port
- Swagger configuration
