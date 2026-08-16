package com.example.orderms.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("SecurityConfig Unit Tests")
class SecurityConfigTest {

    @Test
    @DisplayName("When passwordEncoder bean initialized then return valid BCryptPasswordEncoder")
    void whenPasswordEncoder_thenReturnValidEncoder() {
        // Arrange
        SecurityConfig config = new SecurityConfig();

        // Act
        PasswordEncoder encoder = config.passwordEncoder();

        // Assert
        assertThat(encoder).isNotNull();
        String rawPassword = "password123";
        String encoded = encoder.encode(rawPassword);
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
        assertThat(encoder.matches("wrongPassword", encoded)).isFalse();
    }

    @Test
    @DisplayName("When configure HttpSecurity then configure security filters without error")
    void whenConfigureHttpSecurity_thenConfigureSuccessfully() {
        // Arrange
        SecurityConfig config = new SecurityConfig();
        ObjectPostProcessor<Object> objectPostProcessor = new ObjectPostProcessor<Object>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };
        AuthenticationManagerBuilder authBuilder = new AuthenticationManagerBuilder(objectPostProcessor);
        
        StaticApplicationContext context = new StaticApplicationContext();
        context.refresh();

        Map<Class<?>, Object> sharedObjects = new HashMap<>();
        sharedObjects.put(ObjectPostProcessor.class, objectPostProcessor);
        sharedObjects.put(AuthenticationManagerBuilder.class, authBuilder);
        sharedObjects.put(org.springframework.context.ApplicationContext.class, context);

        HttpSecurity http = new HttpSecurity(objectPostProcessor, authBuilder, sharedObjects);

        // Act & Assert
        assertThatCode(() -> config.configure(http)).doesNotThrowAnyException();
        context.close();
    }

    @Test
    @DisplayName("When configure AuthenticationManagerBuilder then register in-memory users")
    void whenConfigureAuthenticationManagerBuilder_thenRegisterUsersSuccessfully() {
        // Arrange
        SecurityConfig config = new SecurityConfig();
        ObjectPostProcessor<Object> objectPostProcessor = new ObjectPostProcessor<Object>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };
        AuthenticationManagerBuilder auth = new AuthenticationManagerBuilder(objectPostProcessor);

        // Act & Assert
        assertThatCode(() -> config.configure(auth)).doesNotThrowAnyException();
    }
}
