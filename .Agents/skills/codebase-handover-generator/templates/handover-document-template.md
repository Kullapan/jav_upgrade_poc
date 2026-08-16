# 📘 Technical Handover & Architecture Specification

## 1. Executive Summary & Tech Stack Matrix

**System Purpose**: <Concise 2-3 sentence overview of service role and business domain>

### Tech Stack Matrix
| Category | Technology / Library | Version | Project Usage |
| --- | --- | --- | --- |
| Language & Runtime | <e.g. Java 21 / Kotlin 2.0 / Node 20> | <version> | Core runtime |
| Framework | <e.g. Spring Boot 3.3 / NestJS 10> | <version> | Application framework & DI |
| Persistence & ORM | <e.g. Hibernate 6 / Prisma / PostgreSQL> | <version> | Database access layer |
| Messaging & Broker | <e.g. Apache Kafka / RabbitMQ> | <version> | Asynchronous event stream |
| Testing | <e.g. JUnit 5 / MockK / Mockito / Jest> | <version> | Test suite execution |
| Build & Packaging | <e.g. Gradle 8.5 / Docker / Helm> | <version> | Build automation & containers |

## 2. Architecture, Component Hierarchy & Security

### System Architecture Diagram
```mermaid
flowchart TB
    %% Architecture Diagram
```

### Directory & Module Taxonomy
| Directory / Path | Domain Responsibility | Key Interface / Entry Files |
| --- | --- | --- |
| `src/.../controller` | Ingress HTTP REST endpoints | `OrderController.java` |
| `src/.../service` | Core business & transaction logic | `OrderServiceImpl.java` |
| `src/.../repository` | Persistence & database access | `OrderRepository.java` |

### Security & Authentication Model
- **Auth Type**: <JWT / OAuth2 / API Key / Session>
- **Filter Chain / Middleware**: <e.g. JwtAuthenticationFilter>
- **Route Authorization Guards**: <e.g. ROLE_ADMIN, @PreAuthorize>
- **CORS / CSRF Policies**: <e.g. Stateless REST, CORS allowed origins>

## 3. Core Workflows, API Contracts & Sequence Diagrams

### API & Async Event Catalog
| Route / Topic | Protocol / Verb | Auth Scope | Request DTO / Payload | Response DTO / Side Effect |
| --- | --- | --- | --- | --- |
| `/api/v1/orders` | POST | USER | `CreateOrderRequest` | `OrderResponse (201 Created)` |
| `order-events` | Kafka Event | Internal | `OrderCreatedEvent` | Triggers inventory check |

### Primary Workflow Sequence Diagram
```mermaid
sequenceDiagram
    %% Primary Workflow Sequence
```

## 4. Data Models, Migrations & State Management

### Entity-Relationship Diagram
```mermaid
erDiagram
    %% Entity Relationship Model
```

### State Machine & Enums
- **Status Lifecycle**: `PENDING` ➔ `PROCESSING` ➔ `CONFIRMED` / `CANCELLED`
- **Caching & In-Memory State**: <e.g. Redis hash key: `orders:{id}`, TTL 3600s>

### Database Migrations
- **Tool**: <Flyway / Liquibase / Prisma>
- **Location**: `src/main/resources/db/migration`
- **Execution Command**: `./gradlew flywayMigrate`

## 5. Local Setup, Configuration & Verification

### Environment Configuration Matrix
| Variable Name | Config Key | Purpose | Default / Sample | Required? |
| --- | --- | --- | --- | --- |
| `DB_HOST` | `spring.datasource.url` | Database host URL | `localhost:5432/orders_db` | Yes |
| `JWT_SECRET` | `app.security.jwt.secret` | Signing key | `[SECRET - INJECT AT RUNTIME]` | Yes |

### Developer Execution Workflow
```bash
# 1. Start local backing infrastructure
docker-compose up -d
# 2. Run migrations
./gradlew flywayMigrate
# 3. Start local application
./gradlew bootRun
# 4. Execute test suite
./gradlew test jacocoTestReport
```

## 6. Code Gotchas, Telemetry & First PR Targets

### Codebase Gotchas & Complexities
- ⚠️ **Gotcha 1**: <e.g. Custom interceptor mutates request context before validation>
- ⚠️ **Gotcha 2**: <e.g. Soft delete filter requires `@Where` annotation on relationships>

### Observability & Logging
- **Correlation ID**: Injected into logging MDC via TraceFilter as `X-Correlation-Id`.
- **Health Checks**: Available at `/actuator/health` and `/actuator/prometheus`.

### First PR Recommendations
- **Task 1**: <e.g. Add validation check for empty SKU in CreateOrderRequest>
- **Task 2**: <e.g. Write slice test for OrderRepository findByStatus custom query>
