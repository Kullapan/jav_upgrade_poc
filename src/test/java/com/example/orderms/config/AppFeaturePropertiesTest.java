package com.example.orderms.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AppFeatureProperties Unit Tests")
class AppFeaturePropertiesTest {

    @Test
    @DisplayName("Given property values when instantiated then getters return configured values")
    void givenPropertyValues_whenInstantiated_thenGettersReturnValues() {
        // Arrange & Act
        AppFeatureProperties properties = new AppFeatureProperties(
                "https://api.gateway.example/pay",
                5000,
                10000,
                true
        );

        // Assert
        assertThat(properties.getPaymentGatewayUrl()).isEqualTo("https://api.gateway.example/pay");
        assertThat(properties.getConnectTimeoutMs()).isEqualTo(5000);
        assertThat(properties.getReadTimeoutMs()).isEqualTo(10000);
        assertThat(properties.isEnableLegacyMetrics()).isTrue();
    }
}
