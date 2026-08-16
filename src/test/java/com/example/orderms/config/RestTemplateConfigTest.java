package com.example.orderms.config;

import com.example.orderms.client.CustomClientErrorHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestTemplateConfig Unit Tests")
class RestTemplateConfigTest {

    @Mock
    private AppFeatureProperties properties;

    @Mock
    private CustomClientErrorHandler errorHandler;

    @Test
    @DisplayName("Given valid properties and errorHandler when restTemplate bean initialized then return configured RestTemplate")
    void givenPropertiesAndHandler_whenRestTemplate_thenReturnConfiguredRestTemplate() {
        // Arrange
        RestTemplateConfig config = new RestTemplateConfig();

        given(properties.getConnectTimeoutMs()).willReturn(3000);
        given(properties.getReadTimeoutMs()).willReturn(5000);

        // Act
        RestTemplate restTemplate = config.restTemplate(properties, errorHandler);

        // Assert
        assertThat(restTemplate).isNotNull();
        assertThat(restTemplate.getErrorHandler()).isEqualTo(errorHandler);
    }
}
