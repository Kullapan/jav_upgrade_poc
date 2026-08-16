package com.example.orderms.autoconfigure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LegacyMetricsService Unit Tests")
class LegacyMetricsServiceTest {

    private LegacyMetricsService sut;

    @BeforeEach
    void setUp() {
        sut = new LegacyMetricsService();
    }

    @Test
    @DisplayName("Given new LegacyMetricsService when getOrderCount then return 0")
    void givenNewService_whenGetOrderCount_thenReturnZero() {
        assertThat(sut.getOrderCount()).isZero();
    }

    @Test
    @DisplayName("Given LegacyMetricsService when incrementOrderCount then return incremented value")
    void givenService_whenIncrementOrderCount_thenReturnIncrementedValue() {
        // Act & Assert
        assertThat(sut.incrementOrderCount()).isEqualTo(1L);
        assertThat(sut.incrementOrderCount()).isEqualTo(2L);
        assertThat(sut.getOrderCount()).isEqualTo(2L);
    }
}
