# Javax to Jakarta Namespace Migration Guide

## 1. Core Package Mapping Matrix
| Domain | Legacy Package (Java 11 / Spring Boot 2.7) | Modern Package (Java 17+ / Spring Boot 3.x) | Key Artifact Dependency |
| --- | --- | --- | --- |
| JPA / Persistence | `javax.persistence.*` | `jakarta.persistence.*` | `jakarta.persistence:jakarta.persistence-api` |
| Bean Validation | `javax.validation.*` | `jakarta.validation.*` | `org.springframework.boot:spring-boot-starter-validation` |
| Servlet API | `javax.servlet.*` | `jakarta.servlet.*` | `jakarta.servlet:jakarta.servlet-api:6.0+` |
| Annotations | `javax.annotation.*` | `jakarta.annotation.*` | `jakarta.annotation:jakarta.annotation-api` |
| Transactions | `javax.transaction.*` | `jakarta.transaction.*` | `jakarta.transaction:jakarta.transaction-api` |
| Mail | `javax.mail.*` | `jakarta.mail.*` | `jakarta.mail:jakarta.mail-api` |
| XML / JAXB | `javax.xml.bind.*` | `jakarta.xml.bind.*` | `jakarta.xml.bind:jakarta.xml.bind-api` |
| WebSocket | `javax.websocket.*` | `jakarta.websocket.*` | `jakarta.websocket:jakarta.websocket-api` |

## 2. Critical Exceptions (DO NOT Migrate)
Retain `javax.*` for core Java SE platform packages:
- `javax.sql.DataSource`
- `javax.net.ssl.*`
- `javax.crypto.*`
- `javax.xml.namespace.*`
- `javax.security.auth.x500.X500Principal`

## 3. QueryDSL & Annotation Processors
Update the classifier for QueryDSL with Jakarta persistence in `build.gradle`:
```groovy
dependencies {
    implementation("com.querydsl:querydsl-jpa:5.1.0:jakarta")
    annotationProcessor("com.querydsl:querydsl-apt:5.1.0:jakarta")
    annotationProcessor("jakarta.persistence:jakarta.persistence-api")
}
```
