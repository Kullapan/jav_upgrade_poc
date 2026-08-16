# Spring Security 6 & Spring Boot 3 Configuration Migration

## 1. Structural Paradigm Shift
Spring Security 6 removes `WebSecurityConfigurerAdapter`. Use component-based `SecurityFilterChain` bean declarations and lambda DSL syntax.

## 2. Before & After Code Comparison

### Legacy Spring Security 5.x (Spring Boot 2.7 / Java 11)
```java
// DEPRECATED in Spring Security 6
@Configuration
@EnableWebSecurity
public class LegacySecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/public/**", "/actuator/health").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    }
}
```

### Modern Spring Security 6.x (Spring Boot 3.x / Java 21)
```java
// MODERN Spring Security 6
@Configuration
@EnableWebSecurity
public class ModernSecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**", "/actuator/health").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        return http.build();
    }
}
```

## 3. Key Migration Directives
- **requestMatchers over antMatchers**: Use `requestMatchers(...)` to automatically apply MVC or Ant matching based on servlet context.
- **Lambda DSL Enforcement**: Avoid chaining with `.and()`; use method reference or lambda configurations `auth -> auth...`.
- **CORS Configuration**: Declare a `@Bean public CorsConfigurationSource corsConfigurationSource()`.
