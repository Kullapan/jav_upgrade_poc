package com.example.orderms.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
@DisplayName("CorrelationIdFilter Unit Tests")
class CorrelationIdFilterTest {

    private CorrelationIdFilter sut;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Captor
    private ArgumentCaptor<String> headerValueCaptor;

    @BeforeEach
    void setUp() {
        sut = new CorrelationIdFilter();
        MDC.clear();
    }

    @Test
    @DisplayName("Given request with existing X-Correlation-Id when doFilterInternal then preserve ID and populate MDC")
    void givenRequestWithCorrelationId_whenDoFilterInternal_thenPreserveIdInMdcAndHeader() throws ServletException, IOException {
        // Arrange
        String existingCorrelationId = "corr-12345-abcde";
        given(request.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER)).willReturn(existingCorrelationId);

        AtomicReference<String> mdcDuringFilter = new AtomicReference<>();
        willAnswer(invocation -> {
            mdcDuringFilter.set(MDC.get("correlationId"));
            return null;
        }).given(filterChain).doFilter(request, response);

        // Act
        sut.doFilterInternal(request, response, filterChain);

        // Assert
        then(response).should(times(1)).setHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, existingCorrelationId);
        then(filterChain).should(times(1)).doFilter(request, response);

        // Verify MDC was populated during filterChain execution
        assertThat(mdcDuringFilter.get()).isEqualTo(existingCorrelationId);

        // Verify MDC was cleaned up after filterChain execution
        assertThat(MDC.get("correlationId")).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("Given request without or with blank X-Correlation-Id when doFilterInternal then generate UUID and populate MDC")
    void givenRequestWithoutCorrelationId_whenDoFilterInternal_thenGenerateUuidAndSetInMdcAndHeader(String emptyHeader) throws ServletException, IOException {
        // Arrange
        given(request.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER)).willReturn(emptyHeader);

        AtomicReference<String> mdcDuringFilter = new AtomicReference<>();
        willAnswer(invocation -> {
            mdcDuringFilter.set(MDC.get("correlationId"));
            return null;
        }).given(filterChain).doFilter(request, response);

        // Act
        sut.doFilterInternal(request, response, filterChain);

        // Assert
        then(response).should(times(1)).setHeader(headerValueCaptor.capture(), headerValueCaptor.capture());
        String capturedHeaderName = headerValueCaptor.getAllValues().get(0);
        String capturedHeaderVal = headerValueCaptor.getAllValues().get(1);

        assertThat(capturedHeaderName).isEqualTo(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertThat(capturedHeaderVal).isNotBlank();
        assertThat(capturedHeaderVal).matches("^[0-9a-fA-F\\-]{36}$");

        // Verify MDC contained the generated UUID
        assertThat(mdcDuringFilter.get()).isEqualTo(capturedHeaderVal);

        // Verify MDC cleanup
        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    @DisplayName("Given FilterChain throws exception when doFilterInternal then ensure MDC is cleaned up in finally block")
    void givenFilterChainThrowsException_whenDoFilterInternal_thenEnsureMdcCleanedUp() throws ServletException, IOException {
        // Arrange
        given(request.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER)).willReturn("test-corr-id");
        willThrow(new ServletException("Downstream error")).given(filterChain).doFilter(request, response);

        // Act & Assert
        assertThatThrownBy(() -> sut.doFilterInternal(request, response, filterChain))
                .isInstanceOf(ServletException.class)
                .hasMessage("Downstream error");

        // Verify MDC is cleared even when exception occurs
        assertThat(MDC.get("correlationId")).isNull();
    }
}
