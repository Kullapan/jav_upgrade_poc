# Java Spring Boot Migration Assessment Matrix

| Layer / Component | Current Baseline (Java 11 / SB 2.7) | Target State (Java 21 / SB 3.x) | Impact & Action Required |
| --- | --- | --- | --- |
| JDK Runtime | Java 11 | Java 21 LTS | Update compiler version & toolchain block |
| Build Wrapper | Gradle 7.x / Maven 3.6 | Gradle 8.5+ / Maven 3.9+ | Upgrade wrapper via gradle wrapper --gradle-version 8.5 |
| Namespace | javax.persistence.*, javax.validation.* | jakarta.persistence.*, jakarta.validation.* | Replace package imports across domain & service layers |
| Spring Security | WebSecurityConfigurerAdapter / antMatchers | SecurityFilterChain / requestMatchers / Lambda DSL | Refactor security configuration class |
| Spring Cloud | 2021.0.x (Kilburn) | 2023.0.x (Leyton) | Upgrade Spring Cloud BOM dependency management |
| Configuration | spring.redis.* | spring.data.redis.* | Remap configuration keys in application.yml |
| Unit Testing | JUnit 5 + Mockito 4.x | JUnit 5 + Mockito 5.x + ByteBuddy | Verify test compilation via ./gradlew test |
