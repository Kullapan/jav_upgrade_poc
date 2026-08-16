# Order & Payment Service (Java 21 LTS / Spring Boot 4.1.0)

A modern, production-grade Spring Boot 4 microservice upgraded from **Java 11 (Spring Boot 2.7.18)** to **Java 21 LTS** and **Spring Boot 4.1.0** (Spring Framework 7).

> 📖 **Comprehensive Architecture & Onboarding Handover:** See [HANDOVER.md](HANDOVER.md) for Mermaid component and sequence diagrams, API catalog, entity relationship schemas, and local developer setup guide.

---

## 🛠 Tech Stack

- **Java Version:** Java 21 LTS
- **Spring Boot:** `4.1.0` (Spring Framework 7)
- **Build Tool:** Apache Maven 3.9+
- **In-Memory Database:** H2 (`jdbc:h2:mem:orderdb`)
- **Key Dependencies & Tooling:**
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa` (Hibernate 6 / 7)
  - `spring-boot-starter-security` (Spring Security 6 / 7)
  - `spring-boot-starter-validation` (Jakarta Validation)
  - `spring-boot-starter-actuator`
  - `org.apache.httpcomponents.client5:httpclient5` (Apache HttpClient 5)
  - `org.projectlombok:lombok:1.18.36`
  - `org.mapstruct:mapstruct:1.5.5.Final`
  - `org.jacoco:jacoco-maven-plugin:0.8.12`

---

## 🔄 Modernization & Migration Summary

| Category | Baseline (Java 11 / Spring Boot 2.7) | Modernized State (Java 21 / Spring Boot 4.1.0) |
|---|---|---|
| **JDK & Language** | Java 11 | **Java 21 LTS** with `-parameters` reflection flag |
| **Framework Base** | Spring Boot 2.7.18 (Spring 5.3.31) | **Spring Boot 4.1.0** (Spring 7.0.8) |
| **Namespace** | `javax.persistence.*`, `javax.validation.*`, `javax.servlet.*` | **`jakarta.persistence.*`**, **`jakarta.validation.*`**, **`jakarta.servlet.*`** |
| **Security Architecture** | `WebSecurityConfigurerAdapter`, `antMatchers()` | **`SecurityFilterChain`** bean, **`InMemoryUserDetailsManager`**, Lambda DSL |
| **HTTP Client** | Legacy Apache HttpClient 4 (`org.apache.http.*`) | **Apache HttpClient 5** (`org.apache.hc.client5.http.*`, `Timeout`) |
| **JSON Mapping** | Vladmihalcea `hibernate-types-52` (`@TypeDef`, `@Type`) | Hibernate 6 Native **`@JdbcTypeCode(SqlTypes.JSON)`** |
| **Payment Gateway** | External public `httpbin.org` | **Internal Mock Gateway** (`/api/public/mock-payment-gateway`) |
| **Auto-Configuration** | `META-INF/spring.factories` + `@Configuration` | **`META-INF/spring/...AutoConfiguration.imports`** + **`@AutoConfiguration`** |
| **Configuration Properties** | Class-level `@ConstructorBinding` | Implicit single-constructor binding |

---

## 📁 Project Structure

```
├── pom.xml
├── README.md
├── HANDOVER.md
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
    │   │       │   ├── MockPaymentGatewayController.java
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
    │       │   └── spring/
    │       │       └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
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
                │   ├── MockPaymentGatewayControllerTest.java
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
- **JDK 21 LTS**
- **Apache Maven 3.9+**

### 1. Build and Verify the Project
```bash
mvn clean verify
```

### 2. Run the Application
```bash
mvn spring-boot:run
```
*Or run the packaged JAR directly:*
```bash
java -jar target/order-payment-service-1.0.0-SNAPSHOT.jar
```

The application starts on port `8080`.

---

## 🧪 Testing & Code Coverage

### 1. Run Unit Tests (JUnit 5 & Mockito)
```bash
mvn clean test
```
- **Total Tests:** 75
- **Pass Rate:** 100% (0 failures, 0 errors, 0 skipped)

### 2. JaCoCo Coverage Report
```bash
mvn jacoco:report
```
- **Target Coverage:** $\ge 80\%$
- **Achieved Instruction Coverage:** **99.51%**
- **HTML Report Path:** `target/site/jacoco/index.html`

### 3. Live End-to-End Endpoint Verification
An automated PowerShell script is included to test all endpoints against the running server:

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

### 1. Public Endpoints (No Auth Required)
- **Ping:**
  ```bash
  curl -X GET http://localhost:8080/api/public/ping
  ```
- **Actuator Health:**
  ```bash
  curl -X GET http://localhost:8080/actuator/health
  ```
- **Mock Payment Gateway:**
  ```bash
  curl -X POST http://localhost:8080/api/public/mock-payment-gateway \
    -H "Content-Type: application/json" \
    -d '{"orderId": 1, "amount": 249.99, "customerEmail": "alice@example.com", "currency": "USD"}'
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

- **Pay Order (Invokes Payment Gateway via HttpClient 5 RestTemplate):**
  ```bash
  curl -u user:user123 -X POST http://localhost:8080/api/orders/1/pay
  ```
