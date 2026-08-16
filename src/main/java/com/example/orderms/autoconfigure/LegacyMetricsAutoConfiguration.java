package com.example.orderms.autoconfigure;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Breaking Point 6: Auto-configuration class registered via META-INF/spring.factories.
 * In Spring Boot 3.0+, auto-configurations must be registered in
 * META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
 * and typically annotated with @AutoConfiguration instead of @Configuration.
 */
@Configuration
@ConditionalOnClass(LegacyMetricsService.class)
@ConditionalOnProperty(prefix = "app.feature", name = "enable-legacy-metrics", havingValue = "true", matchIfMissing = true)
public class LegacyMetricsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LegacyMetricsService legacyMetricsService() {
        return new LegacyMetricsService();
    }
}
