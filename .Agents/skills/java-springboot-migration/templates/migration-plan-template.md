# Phased Migration Execution Plan

## 1. Executive Summary

**Target Java Version**: Java 21 (LTS)

**Target Spring Boot Version**: Spring Boot 3.3.x (with roadmap to 4.x)

**Primary Breaking Changes**: Jakarta EE 10 namespace, Spring Security 6, Spring Framework 6

## 2. Phased Milestone Checklist

- **Milestone 1**: Update Build Toolchain (build.gradle / pom.xml, Gradle Wrapper 8.5+)

- **Milestone 2**: Perform Javax to Jakarta Namespace Conversion (javax.* ➔ jakarta.*)

- **Milestone 3**: Refactor Spring Security 6 Configuration (SecurityFilterChain + Lambda DSL)

- **Milestone 4**: Update Deprecated Configuration Properties (application.yml)

- **Milestone 5**: Native Build & Verification (./gradlew clean check / ./gradlew test jacocoTestReport)
