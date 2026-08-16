package com.example.orderms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;

/**
 * Breaking Point 6: Class-level @ConstructorBinding is deprecated/removed in Spring Boot 3.x
 * in favor of constructor-level @ConstructorBinding or implicit single-constructor binding.
 */
@ConstructorBinding
@ConfigurationProperties(prefix = "app.feature")
public class AppFeatureProperties {

    private final String paymentGatewayUrl;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;
    private final boolean enableLegacyMetrics;

    public AppFeatureProperties(String paymentGatewayUrl, int connectTimeoutMs, int readTimeoutMs, boolean enableLegacyMetrics) {
        this.paymentGatewayUrl = paymentGatewayUrl;
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.enableLegacyMetrics = enableLegacyMetrics;
    }

    public String getPaymentGatewayUrl() {
        return paymentGatewayUrl;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public boolean isEnableLegacyMetrics() {
        return enableLegacyMetrics;
    }
}
