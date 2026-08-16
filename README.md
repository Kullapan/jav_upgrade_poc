# Order & Payment Service (Spring Boot 2.7 / Java 11 Migration Benchmark POC)

A fully functional, runnable Spring Boot 2.7 application designed as a **Migration Benchmark POC** for evaluating automated and manual migration tools (such as OpenRewrite, Moderne, or manual refactoring) to **Spring Boot 3.x** and **Java 21**.

This codebase intentionally incorporates architectural patterns, configurations, and external library integrations known to break upon upgrading to Spring Boot 3.x and Java 21.

> 📖 **Comprehensive Architecture & Onboarding Handover:** See [HANDOVER.md](HANDOVER.md) for full Mermaid component and sequence diagrams, API catalog, entity relationship schemas, and local developer setup guide.

---

## 🛠 Tech Stack

- **Java Version:** OpenJDK 11 (compiles and runs on JDK 11 and JDK 17/21)
- **Spring Boot:** `2.7.18`
- **Build Tool:** Apache Maven 3.9+
- **In-Memory Database:** H2 (`jdbc:h2:mem:orderdb`)
- **Key Dependencies:**
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-security`
  - `spring-boot-starter-validation`
  - `spring-boot-starter-actuator`
  - `org.apache.httpcomponents:httpclient:4.5.14` (Legacy Apache HttpClient 4)
  - `com.vladmihalcea:hibernate-types-52:2.21.1` (Hibernate 5 JSON types)
  - `org.projectlombok:lombok:1.18.30`
  - `org.mapstruct:mapstruct:1.5.5.Final`

---

## ⚠️ Intentional Migration Breaking Points

| # | Benchmark Category | Implementation in this POC | Breaking Reason in Spring Boot 3 / Java 21 |
|---|---|---|---|
| **1** | **HTTP Client & RestTemplate** | `RestTemplateConfig.java` uses `org.apache.http.*`, `PoolingHttpClientConnectionManager`, and `HttpComponentsClientHttpRequestFactory`. | Spring 6 / Boot 3 removed support for Apache HttpClient 4; requires Apache HttpClient 5 (`org.apache.hc.client5.*`). |
| **2** | **Jakarta EE Namespace (`javax.*`)** | `OrderEntity.java` (`javax.persistence.*`), `CreateOrderRequest.java` (`javax.validation.*`), and `CorrelationIdFilter.java` (`javax.servlet.*`). | Spring Boot 3 / Java 17+ moved from Java EE (`javax.*`) to Jakarta EE 9/10 (`jakarta.*`). |
| **3** | **Spring Security 5 DSL** | `SecurityConfig.java` extends `WebSecurityConfigurerAdapter`, uses `.authorizeRequests()` and `.antMatchers(...)`. | `WebSecurityConfigurerAdapter` is removed in Spring Security 6; replaced by `SecurityFilterChain` bean and `authorizeHttpRequests()` with `requestMatchers(...)`. |
| **4** | **Parameter Name Reflection** | `OrderController.java` omits explicit `name`/`value` attributes on `@PathVariable Long id` and `@RequestParam String status`. | Spring Framework 6.0+ no longer attempts parameter name deduction via bytecode without `-parameters` compiler flag. |
| **5** | **Hibernate 5 Types & JPQL** | `OrderEntity.java` uses `@TypeDef(name = "json", typeClass = JsonStringType.class)` and `@Type(type = "json")`. | Hibernate 6 removed `@TypeDef` / `@Type`; replaced with native `@JdbcTypeCode(SqlTypes.JSON)` or Hypersistence Utils 6x. |
| **6** | **Auto-Configuration & Properties** | `AppFeatureProperties.java` uses class-level `@ConstructorBinding`. Auto-configuration is registered via `META-INF/spring.factories`. | Class-level `@ConstructorBinding` is removed in Boot 3. Auto-configurations must use `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`. |

---

## 📁 Project Structure

```
├── pom.xml
├── README.md
├── test_endpoints.ps1
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/orderms/
    │   │       ├── OrderApplication.java
    │   │       ├── autoconfigure/
    │   │       │   ├── LegacyMetricsAutoConfiguration.java
    │   │       │   └── LegacyMetricsService.java
    │   │       ├── client/
    │   │       │   ├── CustomClientErrorHandler.java
    │   │       │   └── PaymentGatewayClient.java
    │   │       ├── config/
    │   │       │   ├── AppFeatureProperties.java
    │   │       │   ├── RestTemplateConfig.java
    │   │       │   └── SecurityConfig.java
    │   │       ├── controller/
    │   │       │   ├── GlobalExceptionHandler.java
    │   │       │   └── OrderController.java
    │   │       ├── domain/
    │   │       │   ├── OrderEntity.java
    │   │       │   └── OrderStatus.java
    │   │       ├── dto/
    │   │       │   ├── CreateOrderRequest.java
    │   │       │   ├── OrderResponse.java
    │   │       │   ├── PaymentRequest.java
    │   │       │   └── PaymentResponse.java
    │   │       ├── filter/
    │   │       │   └── CorrelationIdFilter.java
    │   │       ├── mapper/
    │   │       │   └── OrderMapper.java
    │   │       ├── repository/
    │   │       │   └── OrderRepository.java
    │   │       └── service/
    │   │           ├── OrderService.java
    │   │           └── OrderServiceImpl.java
    │   └── resources/
    │       ├── META-INF/
    │       │   └── spring.factories
    │       └── application.yml
    └── test/
        └── java/
            └── com/example/orderms/
                ├── OrderApplicationTest.java
                ├── autoconfigure/
                │   ├── LegacyMetricsAutoConfigurationTest.java
                │   └── LegacyMetricsServiceTest.java
                ├── client/
                │   ├── CustomClientErrorHandlerTest.java
                │   └── PaymentGatewayClientTest.java
                ├── config/
                │   ├── AppFeaturePropertiesTest.java
                │   ├── RestTemplateConfigTest.java
                │   └── SecurityConfigTest.java
                ├── controller/
                │   ├── GlobalExceptionHandlerTest.java
                │   └── OrderControllerTest.java
                ├── domain/
                │   └── OrderEntityTest.java
                ├── dto/
                │   └── DtoAndMapperTest.java
                ├── filter/
                │   └── CorrelationIdFilterTest.java
                └── service/
                    └── OrderServiceImplTest.java
```

---

## 🚀 Quick Start

### Prerequisites
- Java 11 or Java 17/21 (runtime compatible)
- Maven 3.8+

### 1. Build the Project
```bash
mvn clean package -DskipTests
```

### 2. Run the Application
```bash
mvn spring-boot:run
```
*Or run the packaged JAR:*
```bash
java -jar target/order-payment-service-1.0.0-SNAPSHOT.jar
```

The application will start on port `8080`.

---

## 🧪 Testing & Code Coverage

### 1. Run Unit Tests (JUnit 5 & Mockito)
Execute the complete unit test suite located under `src/test/java/`:
```bash
mvn clean test
```

### 2. Generate JaCoCo Coverage Report
Generate the code coverage report (target: >= 80% coverage):
```bash
mvn jacoco:report
```
The HTML coverage report will be available at: `target/site/jacoco/index.html`.

### 3. Automated End-to-End Endpoint Verification Script
An automated PowerShell script is included to test and verify running application endpoints, security, correlation headers, database operations, and payment gateway calls:

```powershell
powershell -ExecutionPolicy Bypass -File .\test_endpoints.ps1
```

---

## 🔐 Credentials & Consoles

| Role | Username | Password |
|---|---|---|
| User | `user` | `user123` |
| Admin | `admin` | `admin123` |

- **H2 Web Console:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:orderdb`
  - **User:** `sa`
  - **Password:** *(leave blank)*
- **Actuator Health:** `http://localhost:8080/actuator/health`

---

## 📡 REST API Reference

### 1. Health & Public Endpoints
- **Public Ping (No Auth):**
  ```bash
  curl -X GET http://localhost:8080/api/public/ping
  ```
- **Actuator Health (No Auth):**
  ```bash
  curl -X GET http://localhost:8080/actuator/health
  ```

### 2. Order Management (Requires Basic Auth `user:user123`)
- **Create Order:**
  ```bash
  curl -u user:user123 -X POST http://localhost:8080/api/orders \
    -H "Content-Type: application/json" \
    -d '{
      "customerName": "Alice Johnson",
      "customerEmail": "alice@example.com",
      "totalAmount": 249.99,
      "metadata": "{\"tier\":\"VIP\",\"source\":\"web_app\"}"
    }'
  ```

- **Get Order by ID:**
  ```bash
  curl -u user:user123 -X GET http://localhost:8080/api/orders/1
  ```

- **Search Orders:**
  ```bash
  curl -u user:user123 -X GET "http://localhost:8080/api/orders?status=CREATED"
  ```

- **Pay Order (Triggers External Gateway Client):**
  ```bash
  curl -u user:user123 -X POST http://localhost:8080/api/orders/1/pay
  ```
