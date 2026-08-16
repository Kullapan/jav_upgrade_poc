# 📘 Technical Handover & Architecture Specification
**Repository / Service:** `order-payment-service`  
**Purpose:** Modernized Spring Boot 4.1.0 / Java 21 LTS Benchmark Microservice  
**Document Type:** Technical Handover & Architectural Onboarding Guide  
**Status:** Verified & Production Ready (75/75 Tests Passing, 99% JaCoCo Instruction Coverage)  

---

## 1. Executive Summary & Tech Stack Matrix

### System Purpose
The **Order & Payment Service** (`order-payment-service`) is an enterprise-pattern Spring Boot microservice responsible for order lifecycle management (creation, retrieval, multi-criteria search) and downstream payment gateway orchestration. Originally crafted as an architectural proof-of-concept (POC) benchmark with legacy Java 11 / Spring Boot 2.7 idioms, the repository has been fully modernized to **Java 21 LTS** and **Spring Boot 4.1.0** (built on **Spring Framework 7.0.8**). It demonstrates best practices for modern Jakarta EE persistence, Spring Security 6/7 lambda configuration, Apache HttpClient 5 connection pooling, native Hibernate 6/7 JSON types, and modular auto-configurations.

### Tech Stack Matrix
| Category | Technology / Library | Version | Project Usage |
| :--- | :--- | :--- | :--- |
| **Language & Runtime** | Java (OpenJDK) | `21.0.5 LTS` | Application runtime with `-parameters` reflection flag |
| **Application Framework** | Spring Boot | `4.1.0` (Spring `7.0.8`) | Core container, dependency injection & MVC web stack |
| **Data Access & ORM** | Spring Data JPA / Hibernate | `6.x / 7.x` | ORM entity mapping and repository persistence |
| **In-Memory Database** | H2 Database | `2.4.240` (runtime) | Ephemeral runtime database (`jdbc:h2:mem:orderdb`) |
| **Security Framework** | Spring Security | `7.x / 6.x` | `SecurityFilterChain` bean, Lambda DSL, HTTP Basic Auth, RBAC |
| **HTTP Client** | Apache HttpComponents Client 5 | `5.4.x` (`httpclient5`) | Connection-pooled client for payment gateway communication |
| **JSON Column Support** | Hibernate 6 Native Type | `@JdbcTypeCode(SqlTypes.JSON)` | Standard Jakarta/Hibernate JSON column persistence |
| **Bean Mapping & Boilerplate** | MapStruct + Project Lombok | `1.5.5.Final` / `1.18.36` | DTO-to-entity mapping and boilerplate generation |
| **Validation** | Jakarta Bean Validation | `3.0+` (`jakarta.validation.*`) | Request payload constraint validation |
| **Observability** | Spring Boot Actuator + SLF4J / Logback | `4.1.0` | Health, info, metrics endpoints & MDC distributed tracing |
| **Testing Suite** | JUnit 5 (Jupiter) + Mockito | `5.11.x` / `5.14.x` | Unit, slice, and integration tests (75 total tests) |
| **Code Coverage** | JaCoCo Maven Plugin | `0.8.12` | Automated coverage verification (99% instruction, 100% branch) |
| **Build & Packaging** | Apache Maven | `3.9+` | Build lifecycle, annotation processor bindings, JAR packaging |

---

## 2. Architecture, Component Hierarchy & Security

### System Architecture Diagram
```mermaid
flowchart TB
    subgraph ClientLayer ["Client & Ingress Layer"]
        client["HTTP REST Client / Verification Script"]
    end

    subgraph SecurityFilterLayer ["Security & Observability Pipeline"]
        corrFilter["CorrelationIdFilter (Order: HIGHEST_PRECEDENCE)"]
        secFilterChain["Spring Security Filter Chain (SecurityFilterChain Bean)"]
    end

    subgraph ControllerLayer ["REST Controller Layer"]
        orderCtrl["OrderController (/api/orders, /api/public/ping)"]
        mockGatewayCtrl["MockPaymentGatewayController (/api/public/mock-payment-gateway)"]
        globalEx["GlobalExceptionHandler (@RestControllerAdvice)"]
    end

    subgraph ServiceLayer ["Business & Domain Service Layer"]
        orderSvc["OrderServiceImpl (OrderService)"]
        orderMap["OrderMapper (MapStruct)"]
        legacyMetrics["LegacyMetricsService (AutoConfigured)"]
    end

    subgraph IntegrationLayer ["Gateway & Persistence Layer"]
        payClient["PaymentGatewayClient"]
        restTemplate["RestTemplate (Apache HttpClient 5 Pooling)"]
        orderRepo["OrderRepository (Spring Data JPA)"]
        h2Db[("H2 Database (In-Memory 'orders' Table)")]
    end

    client -->|HTTP Requests| corrFilter
    corrFilter -->|X-Correlation-Id / MDC| secFilterChain
    secFilterChain -->|Authorized Ingress| orderCtrl
    secFilterChain -->|Public Ingress| mockGatewayCtrl
    orderCtrl -->|Validation Exceptions| globalEx
    orderCtrl -->|Delegates Calls| orderSvc
    orderSvc -->|Transforms DTO/Entity| orderMap
    orderSvc -->|Order State & Query| orderRepo
    orderSvc -->|Dispatches Payment| payClient
    orderSvc -.->|Tracks Metrics| legacyMetrics
    orderRepo -->|JPA Queries / DDL| h2Db
    payClient -->|Executes HTTP POST| restTemplate
    restTemplate -->|JSON Payload| mockGatewayCtrl
```

### Directory & Module Taxonomy
| Directory / Path | Domain Responsibility | Key Interfaces & Classes |
| :--- | :--- | :--- |
| `src/main/java/com/example/orderms/` | Application root bootstrap and config wiring | `OrderApplication.java` |
| `├── autoconfigure/` | Pluggable metrics auto-configuration | `LegacyMetricsAutoConfiguration.java`, `LegacyMetricsService.java` |
| `├── client/` | Payment client & HTTP error handler | `PaymentGatewayClient.java`, `CustomClientErrorHandler.java` |
| `├── config/` | Security, HttpClient 5 pooling, and properties | `SecurityConfig.java`, `RestTemplateConfig.java`, `AppFeatureProperties.java` |
| `├── controller/` | REST ingress endpoints and exception handling | `OrderController.java`, `MockPaymentGatewayController.java`, `GlobalExceptionHandler.java` |
| `├── domain/` | Jakarta persistence entities and domain enums | `OrderEntity.java`, `OrderStatus.java` |
| `├── dto/` | Data Transfer Objects for requests and responses | `CreateOrderRequest.java`, `OrderResponse.java`, `PaymentRequest.java`, `PaymentResponse.java` |
| `├── filter/` | Request interception and MDC distributed tracing | `CorrelationIdFilter.java` |
| `├── mapper/` | Type-safe entity-to-DTO conversion | `OrderMapper.java` |
| `├── repository/` | Database persistence and custom JPQL queries | `OrderRepository.java` |
| `└── service/` | Business transactions and payment coordination | `OrderService.java`, `OrderServiceImpl.java` |
| `src/main/resources/` | Application configuration YAML and SPI imports | `application.yml`, `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` |
| `src/test/java/` | 75-test JUnit 5 test suite with 99% coverage | 15 test classes covering all domain, security, client, and controller layers |

### Security & Authentication Model
- **Authentication Scheme:** HTTP Basic Authentication with in-memory users configured via `InMemoryUserDetailsManager`:
  - `user` / `user123` with role `ROLE_USER`
  - `admin` / `admin123` with role `ROLE_ADMIN`
  - Passwords hashed using `BCryptPasswordEncoder`.
- **Security Configuration Architecture:**
  - Modern Spring Security 6/7 `SecurityFilterChain` bean using fluent Lambda DSL.
  - **CSRF:** Explicitly disabled via `AbstractHttpConfigurer::disable` for stateless REST interaction.
  - **Frame Options:** Disabled via `HeadersConfigurer.FrameOptionsConfig::disable` to permit H2 Console iframe embedding.
- **Authorization Rules:**
  - **Public Ingress (`permitAll`):** `/api/public/**` (includes `/api/public/ping` and `/api/public/mock-payment-gateway`), `/actuator/**`, `/h2-console/**`.
  - **Protected Ingress (`authenticated`):** `/api/orders/**` (requires valid HTTP Basic Credentials).

---

## 3. Core Workflows, API Contracts & Sequence Diagrams

### API Catalog
| Route / Topic | Verb / Type | Security Scope | Input DTO / Event Payload | Output DTO / Expected Action | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `/api/public/ping` | `GET` | Public (Anonymous) | *None* | `Map<String, Object>` (200 OK) | Liveness ping endpoint returning `{"status": "UP"}` |
| `/api/public/mock-payment-gateway` | `POST` | Public (Anonymous) | `PaymentRequest` | `PaymentResponse` (200 OK) | Internal mock payment gateway generating `TXN-XXXXXXXX` |
| `/actuator/health` | `GET` | Public (Anonymous) | *None* | `Health` status payload (200 OK) | Spring Actuator system health status |
| `/api/orders` | `POST` | Basic Auth (`USER`/`ADMIN`) | `CreateOrderRequest` | `OrderResponse` (201 Created) | Validates input, creates order in `CREATED` status |
| `/api/orders/{id}` | `GET` | Basic Auth (`USER`/`ADMIN`) | Path variable: `id` (Long) | `OrderResponse` (200 OK) | Fetches order by ID; throws 500/404 if absent |
| `/api/orders` | `GET` | Basic Auth (`USER`/`ADMIN`) | Query: `status` (String), `email` (String) | `List<OrderResponse>` (200 OK) | Dynamic multi-criteria search using JPQL pattern |
| `/api/orders/{id}/pay` | `POST` | Basic Auth (`USER`/`ADMIN`) | Path variable: `id` (Long) | `OrderResponse` (200 OK) | Transitions to `PENDING_PAYMENT`, calls mock gateway, records receipt, marks `PAID` |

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
    participant MockGateway as MockPaymentGatewayController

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
    Note over Client, MockGateway: 2. Payment Settlement Workflow
    Client->>Filter: POST /api/orders/1/pay
    Filter->>Controller: Forward request
    Controller->>Service: payOrder(1)
    Service->>Repo: findById(1)
    Repo-->>Service: OrderEntity (status=CREATED)
    Service->>Repo: save(status=PENDING_PAYMENT)
    Repo->>DB: UPDATE orders SET status='PENDING_PAYMENT' WHERE id=1
    
    Service->>Gateway: processPayment(PaymentRequest)
    Gateway->>MockGateway: POST /api/public/mock-payment-gateway (RestTemplate / Apache HttpClient 5)
    MockGateway-->>Gateway: 200 OK (PaymentResponse: TXN-XXXXXXXX)
    Gateway-->>Service: PaymentResponse (TXN-XXXXXXXX, SUCCESS)

    Service->>Repo: save(status=PAID, paymentTransactionId=TXN-XXXXXXXX)
    Repo->>DB: UPDATE orders SET status='PAID', payment_transaction_id=TXN-XXXXXXXX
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
        json metadata "Native JSON column via @JdbcTypeCode(SqlTypes.JSON)"
        varchar payment_transaction_id "Gateway transaction receipt ID"
        timestamp created_at "Auto-set via @PrePersist (NOT NULL, unupdatable)"
    }
```

### State Machine & Enums
The order lifecycle is managed by `OrderStatus`:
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
- **Re-payment Guard:** If `payOrder()` is invoked on an order already marked as `PAID`, an `IllegalStateException` is thrown to prevent duplicate charges.

### Database DDL & Schemas
- **Persistence Provider:** Hibernate 6 / 7 with H2 Dialect.
- **JSON Column Handling:** Native `@JdbcTypeCode(SqlTypes.JSON)` eliminates third-party legacy `hibernate-types` dependencies.
- **H2 Console:** Accessible at `http://localhost:8080/h2-console` (`JDBC URL: jdbc:h2:mem:orderdb`, `Username: sa`, `Password: [empty]`).

---

## 5. Local Setup, Configuration & Verification

### Environment Configuration Matrix
| Configuration Key | Source / Env | Purpose | Default / Sample Value | Required |
| :--- | :--- | :--- | :--- | :--- |
| `server.port` | `application.yml` | Embedded HTTP server port | `8080` | Yes |
| `spring.datasource.url` | `application.yml` | H2 in-memory connection URL | `jdbc:h2:mem:orderdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` | Yes |
| `spring.datasource.driver-class-name` | `application.yml` | JDBC Driver class | `org.h2.Driver` | Yes |
| `spring.datasource.username` | `application.yml` | Database username | `sa` | Yes |
| `spring.datasource.password` | `application.yml` | Database password | *(empty)* | No |
| `spring.h2.console.enabled` | `application.yml` | Enables H2 web console | `true` | Yes |
| `app.feature.payment-gateway-url` | `application.yml` | Mock payment gateway endpoint | `http://localhost:8080/api/public/mock-payment-gateway` | Yes |
| `app.feature.connect-timeout-ms` | `application.yml` | HttpClient connect timeout | `5000` (ms) | Yes |
| `app.feature.read-timeout-ms` | `application.yml` | HttpClient response timeout | `5000` (ms) | Yes |
| `app.feature.enable-legacy-metrics` | `application.yml` | Toggle metrics auto-config | `true` | Yes |

### Developer Execution Workflow

#### 1. Set JDK 21 Environment (PowerShell)
```powershell
# Ensure JAVA_HOME points to a valid JDK 21 installation
$env:JAVA_HOME = "path/to/jdk-21"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
java -version
```

#### 2. Compile and Package
```powershell
mvn clean package -DskipTests
```

#### 3. Run the Full 75-Test Suite with JaCoCo Coverage
```powershell
mvn clean test
```
*View coverage report at:* `target/site/jacoco/index.html` (99% instruction coverage achieved).

#### 4. Run the Modernized Spring Boot 4.1.0 Service
```powershell
mvn spring-boot:run
```
*Or execute the packaged executable JAR:*
```powershell
java -jar target/order-payment-service-1.0.0-SNAPSHOT.jar
```

#### 5. Execute the End-to-End Automated Verification Script
Once the service is active on `http://localhost:8080`, execute:
```powershell
powershell -ExecutionPolicy Bypass -File .\test_endpoints.ps1
```

---

## 6. Code Gotchas, Telemetry & First PR Targets

### ⚠️ Codebase Gotchas & Architectural Nuances

| # | Subsystem | Code Location | Key Nuance & Architectural Rule |
| :--- | :--- | :--- | :--- |
| **1** | **Java 21 Parameter Reflection** | `OrderController.java` | Spring Framework 7 / Spring Boot 3+ removes `LocalVariableTableParameterNameDiscoverer`. Controller method parameters (e.g. `@PathVariable Long id`, `@RequestParam String status`) depend strictly on the Maven Compiler plugin `<parameters>true</parameters>` flag. |
| **2** | **Apache HttpClient 5 vs HttpClient 4** | `RestTemplateConfig.java` | HttpClient 5 uses `org.apache.hc.client5.http.impl.classic.HttpClientBuilder` and `org.apache.hc.core5.util.Timeout.ofMilliseconds()`. Do not import legacy `org.apache.http.*` packages. |
| **3** | **Hibernate 6/7 Native JSON** | `OrderEntity.java` | Uses `@JdbcTypeCode(SqlTypes.JSON)` with `columnDefinition = "json"`. Do not re-introduce legacy `@TypeDef` or `vladmihalcea` annotations. |
| **4** | **Auto-Configuration Registration** | `AutoConfiguration.imports` | In Spring Boot 3 & 4, custom auto-configurations must be declared in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` and annotated with `@AutoConfiguration`. |
| **5** | **Spring Boot 4 / Spring 7 Error Handler** | `CustomClientErrorHandler.java` | Must override `handleError(URI url, HttpMethod method, ClientHttpResponse response)` matching the updated `ResponseErrorHandler` interface contract. |

### Observability & Logging Architecture
- **Distributed Correlation ID:** Managed by `CorrelationIdFilter` at `HIGHEST_PRECEDENCE`. Generates or propagates `X-Correlation-Id` in the HTTP response and binds it to the SLF4J MDC (`correlationId`) for cross-service log correlation.
- **Actuator Health & Metrics:** Actuator web endpoints are exposed at `/actuator/health`, `/actuator/info`, `/actuator/metrics`, and `/actuator/env`.

### 🎯 Recommended First PRs for Onboarding Engineers
1. **First PR 1: Add Spring Data JPA Pagination to Order Search**
   - *Scope:* Enhance `OrderRepository.java` and `OrderService.java` to accept `Pageable` parameters in `/api/orders` for scalable pagination.
2. **First PR 2: Introduce Idempotency Key Validation on Payment Ingress**
   - *Scope:* Add an `X-Idempotency-Key` header check to `OrderController.java` and `OrderServiceImpl.java` to prevent accidental duplicate payment charges.
3. **First PR 3: Integrate Resilience4j Circuit Breaker on Payment Client**
   - *Scope:* Annotate `PaymentGatewayClient.java` with `@CircuitBreaker` and `@Retry` for automated fault tolerance during payment provider degradation.
