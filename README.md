# 🔐 e-dish — Auth Service

Microservice responsible for authentication and user management on the e-dish platform. Issues JWT tokens consumed by the API Gateway to protect all other microservices.

## 🏗️ Architecture

This service follows **Hexagonal Architecture** (Ports & Adapters).

## 🚀 Tech Stack

- **Java 21** + **Spring Boot 3.5**
- **Spring Security** — authentication and authorization
- **jjwt 0.12.6** — JWT generation and validation
- **PostgreSQL** (Supabase in production, Docker locally)
- **OpenAPI 3.0** — Contract First approach
- **JaCoCo** — 90% code coverage

## 📋 API Contract

👉 [e-dish Auth Service API v1.0.0](https://app.swaggerhub.com/apis/quantnext/e-dish-auth-service/1.0.0)

Once running locally: `http://localhost:8086/swagger-ui.html`

## ⚡ Getting Started

### Prerequisites

- Java 21
- Docker Desktop
- Maven (or `./mvnw`)

### 1. Start infrastructure

From the `edish-infrastructure` directory:

    docker-compose up -d

### 2. Run the service

    ./mvnw spring-boot:run -Dspring.profiles.active=local

## 🧪 Running Tests

    ./mvnw test

Coverage report at `target/site/jacoco/index.html`.

## 🔑 JWT Payload

Every access token contains:

| Claim | Description |
|-------|-------------|
| `sub` | User email |
| `userId` | User UUID |
| `role` | ADMIN / OWNER / STAFF / KITCHEN |
| `restaurantId` | Restaurant UUID |

## 👥 Roles

| Role | Description |
|------|-------------|
| `ADMIN` | e-dish platform administrator |
| `OWNER` | Restaurant owner |
| `STAFF` | Restaurant staff (waiters) |
| `KITCHEN` | Kitchen staff |

## 🔐 Public Endpoints

| Endpoint | Description |
|----------|-------------|
| `POST /api/v1/auth/login` | Login |
| `POST /api/v1/auth/refresh` | Refresh token |

All other endpoints require a valid JWT.