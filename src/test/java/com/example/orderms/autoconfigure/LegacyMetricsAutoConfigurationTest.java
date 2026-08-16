package com.example.orderms.autoconfigure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LegacyMetricsAutoConfiguration Unit Tests")
class LegacyMetricsAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(LegacyMetricsAutoConfiguration.class));

    @Test
    @DisplayName("When auto-configuration is enabled by default then LegacyMetricsService bean is registered")
    void whenEnabledByDefault_thenLegacyMetricsServiceIsRegistered() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(LegacyMetricsService.class);
            assertThat(context).hasSingleBean(LegacyMetricsAutoConfiguration.class);
        });
    }

    @Test
    @DisplayName("When app.feature.enable-legacy-metrics is false then LegacyMetricsService bean is not registered")
    void whenDisabledByProperty_thenLegacyMetricsServiceIsNotRegistered() {
        contextRunner
                .withPropertyValues("app.feature.enable-legacy-metrics=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(LegacyMetricsService.class);
                });
    }

    @Test
    @DisplayName("When instantiated directly then bean factory method returns non-null service")
    void whenInstantiatedDirectly_thenReturnsService() {
        LegacyMetricsAutoConfiguration config = new LegacyMetricsAutoConfiguration();
        LegacyMetricsService service = config.legacyMetricsService();
        assertThat(service).isNotNull();
    }
}
