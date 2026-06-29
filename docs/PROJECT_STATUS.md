# Project Status

This file tracks what we can honestly claim for the Expense Tracker Backend at each milestone.

## Architecture Decision

We are using a feature-based modular structure:

```text
com.ayush.expensetracker
├── auth
├── expense
├── income
├── budget
├── dashboard
├── report
├── notification
├── admin
└── common
```

This matches the original production-ready project specification and keeps each business feature self-contained. Shared infrastructure such as security, configuration, exceptions, base entities, and API responses lives under `common`.

## Milestone 1: Initial Spring Boot Setup And Auth Foundation

Status: Done

What is included:

- Maven Spring Boot 3 project targeting Java 21
- Feature-based package structure
- PostgreSQL datasource configuration
- Redis cache configuration
- Flyway migrations
- Spring Security configuration
- JWT access token generation and validation
- BCrypt password encoding
- User registration
- Email verification token model and endpoint
- Login endpoint
- Refresh token model and endpoint
- Logout endpoint
- Forgot password token model and endpoint
- Reset password endpoint
- Change password endpoint
- Update profile endpoint
- Current user endpoint
- Global exception handler
- Standard `ApiResponse` and `ErrorResponse`
- Swagger/OpenAPI configuration
- Dockerfile
- Docker Compose for API, PostgreSQL, and Redis
- GitHub Actions CI workflow
- Basic Spring context test scaffold

Important note:

The email verification and forgot password flows currently return development tokens in API responses. Before production deployment, these tokens should be sent through an email provider instead.

## Not Done Yet

These features should not be claimed as completed yet:

- Expense CRUD
- Category APIs
- Income CRUD
- Budget APIs
- Dashboard aggregation APIs
- Reports and analytics
- Recurring transactions
- Notifications
- Receipt upload
- Export to CSV, Excel, or PDF
- Admin APIs
- Full unit and integration test coverage
- Production AWS deployment

## Recommended Commit Sequence From Here

1. `Initial Spring Boot setup and auth foundation`
2. `Add category and expense management`
3. `Add income management`
4. `Add budget tracking and alerts`
5. `Add dashboard analytics APIs`
6. `Add reports and export support`
7. `Add recurring transactions and notifications`
8. `Add receipt upload to S3`
9. `Add admin module`
10. `Harden tests, Docker, CI, and AWS deployment`

## Next Milestone

Build the Category and Expense module:

- Category entity, DTOs, repository, service, controller
- Expense entity, DTOs, repository, service, controller
- User-owned data access
- Pagination
- Sorting
- Search by title
- Filter by category, date range, amount range, payment method, and currency
- Focused unit tests for service behavior
