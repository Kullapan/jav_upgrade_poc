package com.example.orderms.autoconfigure;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class LegacyMetricsService {

    private final AtomicLong orderCounter = new AtomicLong(0);

    public LegacyMetricsService() {
        log.info("Initialized LegacyMetricsService from spring.factories AutoConfiguration");
    }

    public long incrementOrderCount() {
        return orderCounter.incrementAndGet();
    }

    public long getOrderCount() {
        return orderCounter.get();
    }
}
