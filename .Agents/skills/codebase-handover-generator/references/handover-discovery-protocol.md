# Codebase Discovery & Architectural Ingestion Protocol

## 1. Scan Entry Points by Ecosystem
- **Spring Boot (Java/Kotlin)**: Scan `@RestController`, `@Controller`, `@MessageMapping`, `@KafkaListener`, `@RabbitListener`, `@Scheduled`.
- **Node.js / Express / NestJS**: Scan `@Controller()`, `app.use()`, `router.get/post()`, microservice controllers.
- **Go**: Scan `gin.Default()`, `echo.New()`, `http.HandleFunc()`, gRPC `RegisterServiceServer`.
- **Python (FastAPI / Django)**: Scan `@app.get/post`, `APIRouter()`, `urls.py`, Celery tasks `@app.task`.

## 2. Configuration & Secrets Extraction
Look for configuration schemas: `application.yml`, `.env.example`, `config.go`, `settings.py`, `config.ts`.
Map active properties to their code usage. Note defaults and mark secrets as `[SECRET - INJECT AT RUNTIME]`.

## 3. Database Schema & Migration Mapping
Scan migration directories:
- `src/main/resources/db/migration` (Flyway)
- `src/main/resources/db/changelog` (Liquibase)
- `prisma/schema.prisma` (Prisma)
- `alembic/versions` (Alembic)
- `migrations/` (Knex / TypeORM / Django)
