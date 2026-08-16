package com.example.orderms.config;

import com.example.orderms.client.CustomClientErrorHandler;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Breaking Point 1: External API Client & Legacy HTTP Components.
 * Uses Apache HttpClient 4.x (org.apache.http.*) and HttpComponentsClientHttpRequestFactory.
 * In Spring Boot 3.x / Spring 6, Apache HttpClient 4 is no longer supported; it requires
 * Apache HttpClient 5 (org.apache.hc.client5.*) and HttpComponentsClientHttpRequestFactory from Spring 6.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(AppFeatureProperties properties, CustomClientErrorHandler errorHandler) {
        // Legacy Apache HttpClient 4 Pooling Manager
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(50);
        connectionManager.setDefaultMaxPerRoute(20);

        // Legacy RequestConfig
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(properties.getConnectTimeoutMs())
                .setSocketTimeout(properties.getReadTimeoutMs())
                .setConnectionRequestTimeout(properties.getConnectTimeoutMs())
                .build();

        // Legacy HttpClientBuilder
        HttpClient httpClient = HttpClientBuilder.create()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        // Spring 5 HttpComponentsClientHttpRequestFactory with Apache HttpClient 4
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
        requestFactory.setConnectTimeout(properties.getConnectTimeoutMs());
        requestFactory.setReadTimeout(properties.getReadTimeoutMs());

        RestTemplate restTemplate = new RestTemplate(requestFactory);
        restTemplate.setErrorHandler(errorHandler);

        return restTemplate;
    }
}
