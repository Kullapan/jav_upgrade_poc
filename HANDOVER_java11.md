# 📘 Technical Handover & Architecture Specification
**Repository / Service:** `order-payment-service`  
**Purpose:** Spring Boot 2.7 / Java 11 Benchmark Migration POC  
**Document Type:** Technical Handover & Architectural Onboarding Guide  

---

## 1. Executive Summary & Tech Stack Matrix

### System Purpose
The **Order & Payment Service** (`order-payment-service`) is an enterprise-pattern Spring Boot microservice responsible for order lifecycle management (creation, retrieval, filtering) and external payment gateway orchestration. It is designed as an architectural benchmark and proof-of-concept (POC) codebase that intentionally incorporates legacy patterns (Spring Security 5 DSL, `javax.*` namespace, Apache HttpClient 4, Hibernate 5 JSON types, and `spring.factories` auto-configuration) for evaluating automated and manual migration tools (such as OpenRewrite, Moderne, or manual refactoring) transitioning to **Java 21** and **Spring Boot 3.x**.

### Tech Stack Matrix
| Category | Technology / Library | Version | Project Usage |
| :--- | :--- | :--- | :--- |
| **Language & Runtime** | Java (OpenJDK) | `11` (compatible with 17/21) | Core application runtime |
| **Application Framework** | Spring Boot | `2.7.18` | Core container, dependency injection & MVC |
| **Data Access & ORM** | Spring Data JPA / Hibernate | `5.6.15.Final` | ORM entity mapping and repository persistence |
| **In-Memory Database** | H2 Database | `2.1.214` (managed) | Ephemeral runtime database (`jdbc:h2:mem:orderdb`) |
| **Security Framework** | Spring Security | `5.7.11` (managed) | HTTP Basic Auth, RBAC (`USER`, `ADMIN`), CSRF control |
| **HTTP Client** | Apache HttpComponents HttpClient | `4.5.14` | Connection-pooled client for external payment gateway |
| **JSON Column Support** | Vlad Mihalcea `hibernate-types-52` | `2.21.1` | Hibernate 5 custom user type for JSON column persistence |
| **Bean Mapping & Boilerplate** | MapStruct + Project Lombok | `1.5.5.Final` / `1.18.30` | DTO-to-entity mapping and constructor/getter generation |
| **Validation** | Hibernate Validator (`javax.validation`) | `6.2.5.Final` | Request payload constraint validation |
| **Observability** | Spring Boot Actuator + SLF4J / Logback | `2.7.18` | Health, info, metrics, and MDC correlation logging |
| **Testing Suite** | JUnit 5 (Jupiter) + Mockito | `5.8.2` / `4.5.1` | Unit, slice, and integration test coverage (72 tests) |
| **Code Coverage** | JaCoCo Maven Plugin | `0.8.11` | Automated coverage verification (target >= 80%) |
| **Build & Packaging** | Apache Maven | `3.9+` | Build lifecycle, annotation processing, JAR packaging |

---

## 2. Architecture, Component Hierarchy & Security

### System Architecture Diagram
```mermaid
flowchart TB
    subgraph ClientLayer ["Client & Ingress Layer"]
        client["HTTP Rest Client / PowerShell Verification Script"]
    end

    subgraph SecurityFilterLayer ["Security & Observability Pipeline"]
        corrFilter["CorrelationIdFilter (Order: HIGHEST_PRECEDENCE)"]
        secFilterChain["Spring Security Filter Chain (Basic Auth / RBAC)"]
    end

    subgraph ControllerLayer ["REST Controller Layer"]
        orderCtrl["OrderController (/api/orders, /api/public/ping)"]
        globalEx["GlobalExceptionHandler (@RestControllerAdvice)"]
    end

    subgraph ServiceLayer ["Business & Domain Service Layer"]
        orderSvc["OrderServiceImpl (OrderService)"]
        orderMap["OrderMapper (MapStruct)"]
        legacyMetrics["LegacyMetricsService (AutoConfigured)"]
    end

    subgraph IntegrationLayer ["External Gateway & Persistence Layer"]
        payClient["PaymentGatewayClient"]
        restTemplate["RestTemplate (Apache HttpClient 4 Pooling)"]
        orderRepo["OrderRepository (Spring Data JPA)"]
        h2Db[("H2 Database (In-Memory 'orders' Table)")]
        extGateway["External Payment Gateway (httpbin.org/post)"]
    end

    client -->|HTTP Requests| corrFilter
    corrFilter -->|X-Correlation-Id / MDC| secFilterChain
    secFilterChain -->|Authorized Ingress| orderCtrl
    orderCtrl -->|Validation Exceptions| globalEx
    orderCtrl -->|Delegates Calls| orderSvc
    orderSvc -->|Transforms DTO/Entity| orderMap
    orderSvc -->|Order State & Query| orderRepo
    orderSvc -->|Dispatches Payment| payClient
    orderSvc -.->|Tracks Metrics| legacyMetrics
    orderRepo -->|JPA Queries / DDL| h2Db
    payClient -->|Executes HTTP POST| restTemplate
    restTemplate -->|JSON Payload| extGateway
```

### Directory & Module Taxonomy
| Directory / Path | Domain Responsibility | Key Interfaces & Classes |
| :--- | :--- | :--- |
| `src/main/java/com/example/orderms/` | Application root bootstrap and config wiring | `OrderApplication.java` |
| `├── autoconfigure/` | Pluggable metrics auto-configuration | `LegacyMetricsAutoConfiguration.java`, `LegacyMetricsService.java` |
| `├── client/` | External payment gateway client & HTTP error handler | `PaymentGatewayClient.java`, `CustomClientErrorHandler.java` |
| `├── config/` | Security, connection pooling, and properties mapping | `SecurityConfig.java`, `RestTemplateConfig.java`, `AppFeatureProperties.java` |
| `├── controller/` | REST ingress endpoints and exception handling | `OrderController.java`, `GlobalExceptionHandler.java` |
| `├── domain/` | JPA persistence entities and domain enums | `OrderEntity.java`, `OrderStatus.java` |
| `├── dto/` | Data Transfer Objects for requests and responses | `CreateOrderRequest.java`, `OrderResponse.java`, `PaymentRequest.java`, `PaymentResponse.java` |
| `├── filter/` | Request interception and MDC distributed tracing | `CorrelationIdFilter.java` |
| `├── mapper/` | Type-safe entity-to-DTO conversion | `OrderMapper.java` |
| `├── repository/` | Database persistence and custom JPQL queries | `OrderRepository.java` |
| `└── service/` | Business transactions and payment coordination | `OrderService.java`, `OrderServiceImpl.java` |
| `src/main/resources/` | Configuration YAML and SPI auto-config definitions | `application.yml`, `META-INF/spring.factories` |
| `src/test/java/` | Complete 72-test JUnit 5 test suite | Complete module test suites across all 8 functional layers |

### Security & Authentication Model
- **Authentication Scheme:** HTTP Basic Authentication (`user:user123` with role `ROLE_USER`, `admin:admin123` with role `ROLE_ADMIN`). Passwords are encrypted via `BCryptPasswordEncoder`.
- **Security DSL:** Legacy Spring Security 5 `WebSecurityConfigurerAdapter` overriding `configure(HttpSecurity http)` and `configure(AuthenticationManagerBuilder auth)`.
- **Authorization Rules:**
  - **Public Ingress (`permitAll`):** `/api/public/**`, `/actuator/**`, `/h2-console/**`.
  - **Protected Ingress (`authenticated`):** `/api/orders/**`.
- **CSRF & Frame Protection:** CSRF is disabled (`csrf().disable()`) for stateless REST operations; frame options are disabled (`headers().frameOptions().disable()`) to permit the H2 web console iframe rendering.

---

## 3. Core Workflows, API Contracts & Sequence Diagrams

### API Catalog
| Route | Verb | Auth Scope | Request DTO / Params | Response DTO / Status | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `/api/public/ping` | `GET` | Public (Anonymous) | None | `Map<String, Object>` (200 OK) | Liveness ping endpoint returning `{"status": "UP"}` |
| `/actuator/health` | `GET` | Public (Anonymous) | None | `Health` status payload (200 OK) | Spring Actuator health monitoring |
| `/api/orders` | `POST` | Basic Auth (`USER`/`ADMIN`) | JSON: `CreateOrderRequest` | `OrderResponse` (201 Created) | Validates input, creates order in `CREATED` status |
| `/api/orders/{id}` | `GET` | Basic Auth (`USER`/`ADMIN`) | Path variable: `id` (Long) | `OrderResponse` (200 OK) | Fetches single order by ID; throws 500/404 if absent |
| `/api/orders` | `GET` | Basic Auth (`USER`/`ADMIN`) | Query: `status` (String), `email` (String) | `List<OrderResponse>` (200 OK) | Dynamic multi-criteria search using JPQL pattern |
| `/api/orders/{id}/pay` | `POST` | Basic Auth (`USER`/`ADMIN`) | Path variable: `id` (Long) | `OrderResponse` (200 OK) | Sets state to `PENDING_PAYMENT`, calls external gateway, records transaction ID, marks `PAID` |

### Primary Workflow Sequence Diagram (Order Creation & Payment Settlement)
```mermaid
sequenceDiagram
    autonumber
    actor Client as HTTP Client
    participant Filter as CorrelationIdFilter
    participant Controller as OrderController
    participant Service as OrderServiceImpl
    participant Repo as OrderRepository
    participant DB as H2 Database
    participant Gateway as PaymentGatewayClient
    participant External as External Gateway (httpbin)

    %% 1. Order Creation Flow
    Note over Client, DB: 1. Order Creation Workflow
    Client->>Filter: POST /api/orders (CreateOrderRequest)
    Filter->>Filter: Assign X-Correlation-Id & bind to MDC
    Filter->>Controller: Forward request
    Controller->>Service: createOrder(CreateOrderRequest)
    Service->>Repo: save(OrderEntity with status=CREATED)
    Repo->>DB: INSERT INTO orders ...
    DB-->>Repo: Saved OrderEntity (id=1)
    Repo-->>Service: OrderEntity
    Service-->>Controller: OrderResponse (id=1, status=CREATED)
    Controller-->>Client: 201 Created (OrderResponse)

    %% 2. Payment Settlement Flow
    Note over Client, External: 2. Payment Settlement Workflow
    Client->>Filter: POST /api/orders/1/pay
    Filter->>Controller: Forward request
    Controller->>Service: payOrder(1)
    Service->>Repo: findById(1)
    Repo-->>Service: OrderEntity (status=CREATED)
    Service->>Repo: save(status=PENDING_PAYMENT)
    Repo->>DB: UPDATE orders SET status='PENDING_PAYMENT' WHERE id=1
    
    Service->>Gateway: processPayment(PaymentRequest)
    Gateway->>External: POST https://httpbin.org/post (RestTemplate)
    External-->>Gateway: 200 OK (Gateway Receipt)
    Gateway-->>Service: PaymentResponse (TXN-XXXXXXXX, SUCCESS)

    Service->>Repo: save(status=PAID, paymentTransactionId=TXN-XXXXXXXX)
    Repo->>DB: UPDATE orders SET status='PAID', payment_transaction_id=...
    DB-->>Repo: Updated OrderEntity
    Repo-->>Service: Updated OrderEntity
    Service-->>Controller: OrderResponse (status=PAID)
    Controller-->>Client: 200 OK (OrderResponse)
```

---

## 4. Data Models, Migrations & State Management

### Entity-Relationship Model
```mermaid
erDiagram
    ORDERS {
        bigint id PK "Auto-generated Identity"
        varchar customer_name "Customer full name (NOT NULL)"
        varchar customer_email "Customer email (NOT NULL)"
        numeric total_amount "Order amount precision 12, scale 2 (NOT NULL)"
        varchar status "Order status enum string (NOT NULL)"
        json metadata "Arbitrary JSON payload via Vladmihalcea JsonStringType"
        varchar payment_transaction_id "External transaction receipt ID"
        timestamp created_at "Auto-set on persist (NOT NULL, unupdatable)"
    }
```

### State Machine & Enums
The lifecycle of an order is governed by `OrderStatus`:
```
[POST /api/orders] ──> CREATED
                          │
                   [POST /pay]
                          │
                          ▼
                   PENDING_PAYMENT
                          │
          ┌───────────────┴───────────────┐
          │ (Gateway Success)             │ (Manual / Fault)
          ▼                               ▼
        PAID                          CANCELLED
```
- **Re-payment Guard:** If `payOrder()` is called on an order already in `PAID` state, an `IllegalStateException` is thrown immediately.

### Database DDL & Schemas
- **Schema Mode:** In-memory runtime schema managed via Hibernate `spring.jpa.hibernate.ddl-auto: update`.
- **H2 Console:** Accessible at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:orderdb`, Username: `sa`, Password: *empty*).

---

## 5. Local Setup, Configuration & Verification

### Environment Configuration Matrix
| Configuration Key | Source / Env | Purpose | Default / Sample Value | Required |
| :--- | :--- | :--- | :--- | :--- |
| `server.port` | `application.yml` | Embedded Tomcat HTTP port | `8080` | Yes |
| `spring.datasource.url` | `application.yml` | H2 JDBC Connection URL | `jdbc:h2:mem:orderdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` | Yes |
| `spring.datasource.driver-class-name` | `application.yml` | JDBC Driver class | `org.h2.Driver` | Yes |
| `spring.datasource.username` | `application.yml` | DB Username | `sa` | Yes |
| `spring.datasource.password` | `application.yml` | DB Password | *(empty)* | No |
| `spring.h2.console.enabled` | `application.yml` | Toggle H2 web admin UI | `true` | Yes |
| `app.feature.payment-gateway-url` | `application.yml` | External HTTP payment endpoint | `https://httpbin.org/post` | Yes |
| `app.feature.connect-timeout-ms` | `application.yml` | RestTemplate connect timeout | `5000` (ms) | Yes |
| `app.feature.read-timeout-ms` | `application.yml` | RestTemplate read timeout | `5000` (ms) | Yes |
| `app.feature.enable-legacy-metrics` | `application.yml` | Conditional auto-configuration toggle | `true` | Yes |

### Developer Execution Workflow

#### 1. Compile and Package
```powershell
mvn clean package -DskipTests
```

#### 2. Run the Full Test Suite with JaCoCo Coverage
```powershell
mvn clean test
mvn jacoco:report
```
*HTML report generated at:* `target/site/jacoco/index.html`.

#### 3. Run the Spring Boot Application
```powershell
mvn spring-boot:run
```
*Or execute the packaged JAR directly:*
```powershell
java -jar target/order-payment-service-1.0.0-SNAPSHOT.jar
```

#### 4. Run the Automated Endpoint Verification Script
Once the application is up on port `8080`, execute the verification script:
```powershell
powershell -ExecutionPolicy Bypass -File .\test_endpoints.ps1
```

---

## 6. Code Gotchas, Telemetry & First PR Targets

### ⚠️ Benchmark Breaking Points & Architectural Gotchas

| # | Subsystem | Code Location | Benchmark Breaking Pattern & Migration Remedy |
| :--- | :--- | :--- | :--- |
| **1** | **HTTP Client & Connection Pool** | `RestTemplateConfig.java` | **Gotcha:** Uses legacy Apache HttpClient 4 (`org.apache.http.*`) and `HttpComponentsClientHttpRequestFactory`.<br>**Spring 6 / Boot 3 Fix:** Must migrate to Apache HttpClient 5 (`org.apache.hc.client5.http.impl.classic.*`) and Spring 6 `HttpComponentsClientHttpRequestFactory`. |
| **2** | **Jakarta EE Namespace** | `OrderEntity.java`, `CreateOrderRequest.java`, `CorrelationIdFilter.java` | **Gotcha:** Uses legacy `javax.persistence.*`, `javax.validation.*`, and `javax.servlet.*`.<br>**Boot 3 Fix:** Replace all package imports with `jakarta.persistence.*`, `jakarta.validation.*`, and `jakarta.servlet.*`. |
| **3** | **Spring Security 5 DSL** | `SecurityConfig.java` | **Gotcha:** Extends deprecated `WebSecurityConfigurerAdapter` and uses fluent `.authorizeRequests().antMatchers()`.<br>**Security 6 Fix:** Remove base class, declare `@Bean SecurityFilterChain`, and use lambda DSL with `.authorizeHttpRequests(auth -> auth.requestMatchers(...))`. |
| **4** | **Parameter Name Reflection** | `OrderController.java` | **Gotcha:** Uses `@PathVariable Long id` and `@RequestParam String status` without explicit name strings (`@PathVariable("id")`).<br>**Spring 6 Fix:** Either configure Maven compiler with `-parameters` flag or add explicit `name`/`value` arguments. |
| **5** | **Hibernate 5 JSON Types** | `OrderEntity.java` | **Gotcha:** Uses `@TypeDef(name = "json", typeClass = JsonStringType.class)` from Vlad Mihalcea's `hibernate-types-52`.<br>**Hibernate 6 Fix:** Replace with Hibernate 6 standard `@JdbcTypeCode(SqlTypes.JSON)` or migrate to `hypersistence-utils-hibernate-60`. |
| **6** | **Auto-Configuration Registration** | `AppFeatureProperties.java`, `spring.factories` | **Gotcha:** Uses class-level `@ConstructorBinding` and registers auto-configurations via `META-INF/spring.factories`.<br>**Boot 3 Fix:** Move to `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` and annotate with `@AutoConfiguration`. |

### Observability & Logging Architecture
- **Distributed Correlation ID:** Injected by `CorrelationIdFilter` at `HIGHEST_PRECEDENCE`. If the inbound request contains `X-Correlation-Id`, it is preserved; otherwise, a random UUID is created. It is attached to the SLF4J MDC (`correlationId`) and echoed in the HTTP response header.
- **Actuator Health & Metrics:** Actuator web endpoints are exposed at `/actuator/health`, `/actuator/info`, `/actuator/metrics`, and `/actuator/env`.

### 🎯 Recommended First PRs for Onboarding Engineers
1. **First PR 1: Add Pagination & Sorting to Order Search Endpoint**
   - *Scope:* Update `OrderRepository.java` and `OrderService.java` to accept `Pageable` parameters for `/api/orders` to support large result sets cleanly.
2. **First PR 2: Introduce Idempotency Key Header for Payment Processing**
   - *Scope:* Add an `X-Idempotency-Key` header check to `OrderController.java` and `OrderServiceImpl.java` to prevent accidental duplicate charge dispatches.
3. **First PR 3: Add Retry & Circuit Breaker Logic to Payment Gateway Client**
   - *Scope:* Enhance `PaymentGatewayClient.java` with Spring Retry or Resilience4j to handle transient downstream HTTP 5xx failures gracefully.
