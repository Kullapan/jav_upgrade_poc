package com.example.orderms.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Modernized Auto-configuration class using @AutoConfiguration.
 */
@AutoConfiguration
@ConditionalOnClass(LegacyMetricsService.class)
@ConditionalOnProperty(prefix = "app.feature", name = "enable-legacy-metrics", havingValue = "true", matchIfMissing = true)
public class LegacyMetricsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LegacyMetricsService legacyMetricsService() {
        return new LegacyMetricsService();
    }
}
