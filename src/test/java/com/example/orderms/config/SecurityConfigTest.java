package com.example.orderms.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SecurityConfig Unit Tests")
class SecurityConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    ServletWebSecurityAutoConfiguration.class,
                    SecurityConfig.class
            ));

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
    @DisplayName("When userDetailsService bean initialized then register user and admin with encoded passwords")
    void whenUserDetailsService_thenRegisterUsersSuccessfully() {
        // Arrange
        SecurityConfig config = new SecurityConfig();
        PasswordEncoder encoder = config.passwordEncoder();

        // Act
        InMemoryUserDetailsManager userDetailsService = config.userDetailsService(encoder);

        // Assert
        assertThat(userDetailsService).isNotNull();

        UserDetails user = userDetailsService.loadUserByUsername("user");
        assertThat(user).isNotNull();
        assertThat(encoder.matches("user123", user.getPassword())).isTrue();
        assertThat(user.getAuthorities()).anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        UserDetails admin = userDetailsService.loadUserByUsername("admin");
        assertThat(admin).isNotNull();
        assertThat(encoder.matches("admin123", admin.getPassword())).isTrue();
        assertThat(admin.getAuthorities()).anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    @Test
    @DisplayName("When application context loaded then SecurityFilterChain bean is created and configured")
    void whenContextLoaded_thenSecurityFilterChainIsRegistered() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(SecurityFilterChain.class);
            assertThat(context).hasSingleBean(PasswordEncoder.class);
            assertThat(context).hasSingleBean(InMemoryUserDetailsManager.class);
        });
    }
}
