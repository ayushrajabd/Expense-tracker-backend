# AWS Deployment Plan

Recommended deployment path for a resume-ready backend:

## Target AWS Architecture

- Amazon ECR for Docker image storage
- Amazon ECS Fargate for running the Spring Boot API
- Amazon RDS PostgreSQL for the database
- Amazon ElastiCache Redis for caching
- AWS Secrets Manager or SSM Parameter Store for secrets
- Application Load Balancer for public HTTPS traffic
- AWS Certificate Manager for TLS certificates
- Route 53 for domain DNS
- GitHub Actions for CI and later image deployment

## Deployment Phases

### Phase 1: Local Production-Like Run

- Run PostgreSQL, Redis, and API through Docker Compose.
- Confirm Flyway migrations run correctly.
- Confirm Swagger and health endpoints work.

### Phase 2: Cloud Database

- Create RDS PostgreSQL.
- Create a secure database username and password.
- Store credentials in Secrets Manager or SSM.
- Run the API locally against RDS only after security groups are configured safely.

### Phase 3: Container Registry

- Create an ECR repository.
- Build the Docker image.
- Push the image to ECR.

### Phase 4: ECS Fargate

- Create an ECS cluster.
- Create a task definition for the API.
- Inject environment variables from Secrets Manager or SSM.
- Connect the task to RDS and Redis through private networking.

### Phase 5: Public HTTPS API

- Add an Application Load Balancer.
- Attach an ACM certificate.
- Point a domain or subdomain using Route 53.

### Phase 6: CI/CD

- Keep GitHub Actions running tests on pull requests.
- Add a deployment workflow that builds and pushes to ECR.
- Update the ECS service after a successful image push.

## Production Hardening Checklist

- Replace development JWT secret.
- Stop returning verification and reset tokens in API responses.
- Add email provider integration.
- Lock down CORS to known frontend domains.
- Add request logging and trace IDs.
- Add rate limiting for auth endpoints.
- Add database backups.
- Add CloudWatch logs and alarms.
- Add integration tests for critical flows.
