# Expense Tracker Backend

Production-ready Spring Boot backend for a personal finance SaaS-style Expense Tracker.

## Stack

- Java 21, Spring Boot 3, Maven
- PostgreSQL, Spring Data JPA, Flyway
- Spring Security, JWT access tokens, refresh tokens
- Redis caching
- OpenAPI/Swagger
- JUnit 5, Mockito, Testcontainers
- Docker, Docker Compose, GitHub Actions

## Current Status

Phase 1 foundation is scaffolded:

- Feature-based package structure
- Auth module with registration, email verification, login, refresh, logout, forgot/reset password, change password, profile update, and current-user endpoint
- BCrypt password hashing
- JWT access token filter
- Hashed refresh, email verification, and password reset tokens
- Global exception handling and standardized API responses
- Flyway migrations for auth tables and planned domain tables
- Docker Compose for PostgreSQL, Redis, and the API
- OpenAPI docs at `/api/docs`
- Actuator health endpoint at `/api/actuator/health`

## Run Locally

Install Java 21 and Maven, then:

```bash
cd expense-tracker-backend
docker compose up -d postgres redis
mvn spring-boot:run
```

Or run everything in containers:

```bash
cd expense-tracker-backend
docker compose up --build
```

API base URL:

```text
http://localhost:8080/api
```

Swagger:

```text
http://localhost:8080/api/docs
```

## Auth Flow

Register:

```http
POST /api/auth/register
```

The current development response includes `emailVerificationToken`. In production, send this token by email instead of returning it to clients.

Verify email:

```http
POST /api/auth/verify-email
```

Login:

```http
POST /api/auth/login
```

Use the returned access token as:

```text
Authorization: Bearer <accessToken>
```

## AWS Deployment Path

Recommended beginner-friendly production path:

1. Push this project to GitHub.
2. Create an AWS RDS PostgreSQL instance.
3. Create an AWS ElastiCache Redis instance, or temporarily disable Redis cache for a simpler first deployment.
4. Build and push the Docker image to Amazon ECR.
5. Deploy the container on AWS ECS Fargate.
6. Store `JWT_SECRET`, database credentials, and Redis settings in AWS Secrets Manager or SSM Parameter Store.
7. Put an Application Load Balancer in front of ECS.
8. Add HTTPS using AWS Certificate Manager.
9. Point a domain/subdomain to the load balancer using Route 53.

For an internship/new-grad resume, ECS Fargate + RDS + GitHub Actions CI is a strong, realistic deployment story.

## Next Roadmap

1. Expense CRUD with pagination, filtering, sorting, and search
2. Income CRUD and reporting
3. Budgets with 80 percent warning and 100 percent exceeded alerts
4. Dashboard aggregation APIs
5. Reports and analytics
6. Recurring transactions via scheduler
7. Notifications
8. Receipt uploads to S3
9. CSV, Excel, and PDF export
10. Admin module
