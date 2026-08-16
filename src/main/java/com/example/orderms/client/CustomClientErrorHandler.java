package com.example.orderms.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Modernized ResponseErrorHandler compatible with Spring Framework 7 / Spring Boot 4.x.
 */
@Slf4j
@Component
public class CustomClientErrorHandler implements ResponseErrorHandler {

    @Override
    public boolean hasError(ClientHttpResponse response) throws IOException {
        return response.getStatusCode().is4xxClientError() || response.getStatusCode().is5xxServerError();
    }

    @Override
    public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
        handleError(response);
    }

    public void handleError(ClientHttpResponse response) throws IOException {
        String body = new BufferedReader(new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

        log.error("External Payment Gateway Error: Status Code = {}, Status Text = {}, Body = {}",
                response.getStatusCode(), response.getStatusText(), body);

        throw new RuntimeException("Payment Gateway Error: " + response.getStatusCode() + " - " + response.getStatusText());
    }
}
