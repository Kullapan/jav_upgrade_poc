# OpenRewrite Automated Migration Recipes

## 1. Gradle OpenRewrite Setup (build.gradle)
Add the OpenRewrite plugin and Spring Boot 3 recipe module:
```groovy
plugins {
    id("org.openrewrite.rewrite") version "6.23.0"
}
rewrite {
    activeRecipe(
        "org.openrewrite.java.migrate.UpgradeToJava21",
        "org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3"
    )
}
dependencies {
    rewrite("org.openrewrite.recipe:rewrite-spring:5.18.0")
    rewrite("org.openrewrite.recipe:rewrite-migrate-java:2.20.0")
}
```

## 2. Execution Commands via Terminal
```bash
# Dry run to preview changes
./gradlew rewriteDryRun
# Apply automated transformations to codebase
./gradlew rewriteRun
```

## 3. Maven OpenRewrite Setup (pom.xml)
```xml
<plugin>
    <groupId>org.openrewrite.maven</groupId>
    <artifactId>rewrite-maven-plugin</artifactId>
    <version>5.38.0</version>
    <configuration>
        <activeRecipes>
            <recipe>org.openrewrite.java.migrate.UpgradeToJava21</recipe>
            <recipe>org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3</recipe>
        </activeRecipes>
    </configuration>
    <dependencies>
        <dependency>
            <groupId>org.openrewrite.recipe</groupId>
            <artifactId>rewrite-spring</artifactId>
            <version>5.18.0</version>
        </dependency>
    </dependencies>
</plugin>
```
Run via Maven:
```bash
./mvnw rewrite:run
```
