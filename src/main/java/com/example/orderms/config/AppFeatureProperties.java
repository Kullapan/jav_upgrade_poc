package com.example.orderms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Modernized AppFeatureProperties using Spring Boot 3+ implicit constructor binding.
 */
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
