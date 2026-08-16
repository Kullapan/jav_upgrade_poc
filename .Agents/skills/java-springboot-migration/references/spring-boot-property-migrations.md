# Spring Boot Application Configuration Property Remapping

## 1. Commonly Renamed Properties Matrix
| Category | Legacy Property (Spring Boot 2.7) | Modern Property (Spring Boot 3.x) |
| --- | --- | --- |
| Redis | `spring.redis.host` | `spring.data.redis.host` |
| Redis | `spring.redis.port` | `spring.data.redis.port` |
| Redis Password | `spring.redis.password` | `spring.data.redis.password` |
| Redis Timeout | `spring.redis.timeout` | `spring.data.redis.timeout` |
| MongoDB | `spring.data.mongodb.uri` | `spring.data.mongodb.uri` (unchanged) |
| Actuator Endpoints | `management.metrics.export.prometheus.enabled` | `management.prometheus.metrics.export.enabled` |
| Server Path | `server.servlet.context-path` | `server.servlet.context-path` (unchanged) |
| Hibernate Naming | `spring.jpa.hibernate.naming.physical-strategy` | `spring.jpa.hibernate.naming.physical-strategy` |
| SQL Init | `spring.datasource.initialization-mode` | `spring.sql.init.mode` |

## 2. Spring Boot Properties Migrator Dependency
Temporarily catch deprecated properties at application startup during testing:
```groovy
runtimeOnly("org.springframework.boot:spring-boot-properties-migrator")
// (Remove dependency once all properties are verified and updated).
```
