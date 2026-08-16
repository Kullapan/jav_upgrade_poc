package com.example.orderms.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Breaking Point 1: Custom ResponseErrorHandler used with legacy RestTemplate.
 * Note: HttpStatus.series() and exception hierarchy adjustments in Spring Framework 6 / Spring Boot 3.
 */
@Slf4j
@Component
public class CustomClientErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        HttpStatus.Series series = response.getStatusCode().series();
        return series == HttpStatus.Series.CLIENT_ERROR || series == HttpStatus.Series.SERVER_ERROR;
    }

    @Override
    public void handleError(ClientHttpResponse response) throws IOException {
        String body = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

        log.error("External Payment Gateway Error: Status Code = {}, Status Text = {}, Body = {}",
                response.getStatusCode(), response.getStatusText(), body);

        throw new RuntimeException("Payment Gateway Error: " + response.getStatusCode() + " - " + response.getStatusText());
    }
}
