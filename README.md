# ProjectHub

ProjectHub is a Spring Boot backend for managing software projects. It lets small teams organise projects, tasks, and collaboration assets while keeping an auditable history of what happened. The codebase demonstrates production-style patterns (modular architecture, clean service layer, data migrations, integration with external services) that I can discuss during interviews for junior backend roles.

## Highlights
- **JWT-secured REST API.** Sign up and authenticate with `/api/auth` endpoints; all other routes require a bearer token and are protected by a custom JWT filter wired into Spring Security. 
- **Project and membership management.** Owners can create projects, update metadata, control visibility, and invite teammates with role-based checks before mutating membership. 
- **Task workflow with audit trail.** Tasks support status transitions, priorities, effort estimates, deadlines, tagging, and automatic key generation. Every change is written to `task_history`, and notifications are emitted for assignments, updates, and deletions. 
- **Collaboration tooling.** Users can discuss work with comments (soft-deleted then purged on a schedule) and attach files that are validated, stored in S3, and downloaded through signed URLs. 
- **Searchable task backlog.** PostgreSQL full-text search keeps `tasks.search_text` in sync via triggers so `/api/tasks/search?q=` returns ranked matches. 
- **Extensible notifications.** A thin domain service persists structured payloads for task assignments, comments, project invites, and system events, making it easy to plug in email, websockets, or mobile push later. 

## Architecture at a Glance
- **Layered package layout.** Each feature (projects, tasks, tags, attachments, etc.) keeps its API, service, domain, and repository code together for clarity when onboarding. 
- **Database-first schema.** Flyway manages migrations, seeding PostgreSQL with enums, indexes, triggers, and relations required for project management. 
- **Security.** Requests go through Spring Security with stateless JWT authentication. Public endpoints are limited to health checks, Swagger, and auth. 
- **Object storage integration.** Attachments travel through an S3 client and pre-signer with size/type validation to prevent abuse. 
- **Background jobs.** A scheduled task clears soft-deleted comments after an hour; the interval is configurable via `app.soft-delete.interval`. 
- **Observability.** Spring Boot Actuator exposes `/actuator/health` and `/actuator/info` so the service is monitor-friendly. 

## Tech Stack
- Java 21, Spring Boot 3.5, Spring MVC, Spring Data JPA, Spring Security
- PostgreSQL 15 + Flyway migrations
- AWS SDK v2 (S3 client & presigner)
- JSON Web Tokens via `jjwt`
- Springdoc OpenAPI for interactive docs
- Docker & Docker Compose for local orchestration

## Getting Started
### 1. Prerequisites
- Java 21
- Maven Wrapper (`./mvnw`) included
- Docker (for running the database and the app together)

### 2. Clone and configure
```bash
git clone https://github.com/<your-user>/ProjectHub.git
cd ProjectHub
```

Create a `.env` file for secrets and infrastructure configuration:
```dotenv
# JWT configuration (secret must be base64-encoded)
JWT_SECRET_KEY=ZHVtbXktMzItYnl0ZS1rZXktYmFzZTY0LXN0cmluZw==
JWT_EXPIRATION_MS=86400000

# Database overrides for the app container (optional when using docker compose defaults)
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/projecthub_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=123456789

# Object storage (point to AWS S3 or a localstack/minio bucket)
AWS_ACCESS_KEY_ID=localstack
AWS_SECRET_ACCESS_KEY=localstack
AWS_REGION=us-east-1
AWS_S3_BUCKET=projecthub-local
APP_S3_UPLOAD_MAX_SIZE_BYTES=5242880
APP_S3_ALLOWED_CONTENT_TYPES=image/png,image/jpeg,application/pdf
```
These environment variables are consumed by the JWT service, datasource, and S3 integration. 

### 3. Start the stack with Docker
```bash
docker compose up --build
```
- PostgreSQL is exposed on `localhost:5433` and automatically migrates through Flyway.
- The API is available on `http://localhost:8080`.
- Logs stream to your terminal and containers restart unless stopped. 

### 4. Run the app without Docker (optional)
If you already have PostgreSQL running locally, update `src/main/resources/application.properties` with your credentials, then launch the Spring Boot app:
```bash
./mvnw spring-boot:run
```
Flyway runs on startup and applies migrations. 

### 5. Execute automated tests
```bash
./mvnw test
```
Unit and slice tests cover JWT utilities, security filters, and service-layer business rules for projects and users. 

## API Overview
Interactive documentation is hosted at `http://localhost:8080/swagger-ui.html` once the service is running.  Below are the main resource groups:

| Area | Key Endpoints | Notes |
| --- | --- | --- |
| Authentication | `POST /api/auth/register`, `POST /api/auth/login` | Register hashes passwords, login returns JWT tokens.  |
| Projects | `GET/POST /api/projects`, `GET/PUT /api/projects/{id}`, `DELETE /api/projects/{id}/delete` | Ownership checks and notifications around lifecycle events.  |
| Project Members | `GET /api/projects/{id}/members`, `POST /api/projects/{id}/members`, `PATCH /api/projects/{pid}/members/{uid}/role`, `DELETE /api/projects/{pid}/members/{uid}/remove` | Owner-only operations with role validation, invites, and role changes. |
| Tasks | `GET/POST /api/projects/{id}/tasks`, `GET /api/tasks/{id}`, `PUT /api/tasks/{id}/update-*`, `DELETE /api/tasks/{id}/delete`, `GET /api/tasks/search` | Supports manager/user update flows, notifications, and full-text search.  |
| Tags | `POST /api/tasks/{id}/tags`, `POST /api/tasks/{taskId}/tags/{tagId}`, `PUT /api/tasks/{taskId}/tags/{tagId}/edit`, `DELETE /api/tasks/{taskId}/tags/{tagId}/delete`, `GET /api/tags` | Adds colour-coded metadata to tasks.  |
| Comments | `POST /api/tasks/{id}/comment`, `PUT /api/comments/{id}/edit`, `DELETE /api/comments/{id}/delete` | Soft-deletes and records history for auditing.  |
| Attachments | `POST /api/tasks/{id}/attachments`, `GET /api/tasks/{id}/attachments`, `GET /api/attachments/{id}/download`, `DELETE /api/attachments/{id}` | Upload/download protected by S3 validation and permissions.  |

All mutating endpoints rely on `TaskPermissionService` and `ProjectMemberService` to guard actions based on membership, ownership, and roles. 

### Example workflow
1. Register and log in to obtain a JWT.
2. Create a project (`POST /api/projects`).
3. Invite teammates and assign roles.
4. Create tasks, attach files, discuss with comments, and update status as work progresses.
5. Use `/api/tasks/search?q=keyword` to find tasks, or check `/api/projects/{id}` for project-level information.

## Database Schema
Flyway migration `V1__init.sql` defines enum types, relationships, triggers, indexes, and full-text search support. It also enforces constraints like unique project keys and per-project task keys.  Diagramming this migration helped me design a normalized schema with audit tables (`task_history`) and notification storage.

## Project Structure
```
src/
  main/java/com/example/projecthub/
    auth|project|task|comment|attachment|tag|user|role|notification|security|config|common
  main/resources/
    application.properties
    db/migration/V1__init.sql
```
- Feature folders contain API controllers, request/response DTOs, services, domain models, and repositories.
- `common` hosts cross-cutting concerns like exception handling and scheduled jobs.
- `infrastructure/storage/s3` wraps AWS SDK clients and presigned URL logic. 

## Deployment Notes
- The provided Dockerfile packages the Spring Boot application and is used by `docker compose` for local runs. 
- Actuator endpoints simplify readiness probes when deploying to container platforms. 
- Notifications are persisted so future iterations can stream them to websockets or email without changing domain logic. 
