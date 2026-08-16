package com.example.orderms;

import com.example.orderms.config.AppFeatureProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("OrderApplication Unit Tests")
class OrderApplicationTest {

    @Test
    @DisplayName("When OrderApplication is instantiated then succeed without exception")
    void whenInstantiated_thenSucceed() {
        assertThatCode(OrderApplication::new).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("When OrderApplication class inspected then verify Spring Boot configuration annotations")
    void whenInspected_thenVerifyAnnotations() {
        assertThat(OrderApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
        assertThat(OrderApplication.class.isAnnotationPresent(EnableConfigurationProperties.class)).isTrue();

        EnableConfigurationProperties configProps = OrderApplication.class.getAnnotation(EnableConfigurationProperties.class);
        assertThat(configProps.value()).contains(AppFeatureProperties.class);
    }

    @Test
    @DisplayName("When OrderApplication main method invoked with exit arguments then run successfully")
    void whenMain_thenRunSuccessfully() {
        assertThatCode(() -> OrderApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--spring.main.banner-mode=off"
        })).doesNotThrowAnyException();
    }
}
