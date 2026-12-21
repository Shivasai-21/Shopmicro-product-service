package com.shop.product;

import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductMetricsTest {

    private SimpleMeterRegistry registry;
    private ProductMetrics metrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        metrics = new ProductMetrics(registry);
    }

    @AfterEach
    void tearDown() {
        registry.close();
    }

    @Test
    void shouldRecordListRequest() {
        metrics.recordListRequest();

        assertEquals(1.0,
            registry.get("shopmicro.products.list.requests")
                .counter().count());
    }

    @Test
    void shouldRecordProductCreation() {
        metrics.recordProductCreated();

        assertEquals(1.0,
            registry.get("shopmicro.products.created")
                .counter().count());
    }

    @Test
    void shouldRecordProductLookups() {
        metrics.recordProductLookup(true);
        metrics.recordProductLookup(false);

        assertEquals(1.0,
            registry.get("shopmicro.products.lookup")
                .tag("result", "found").counter().count());

        assertEquals(1.0,
            registry.get("shopmicro.products.lookup")
                .tag("result", "not_found").counter().count());
    }

    @Test
    void shouldRecordStockReservations() {
        metrics.recordStockReservation(true);
        metrics.recordStockReservation(false);

        assertEquals(1.0,
            registry.get("shopmicro.products.stock.reservations")
                .tag("result", "success").counter().count());

        assertEquals(1.0,
            registry.get("shopmicro.products.stock.reservations")
                .tag("result", "failure").counter().count());
    }

    @Test
    void shouldRecordStockReleases() {
        metrics.recordStockRelease(true);
        metrics.recordStockRelease(false);

        assertEquals(1.0,
            registry.get("shopmicro.products.stock.releases")
                .tag("result", "success").counter().count());

        assertEquals(1.0,
            registry.get("shopmicro.products.stock.releases")
                .tag("result", "failure").counter().count());
    }

    @Test
    void shouldRecordListDuration() {
        Timer.Sample sample = metrics.startListTimer();
        metrics.stopListTimer(sample);

        assertEquals(1L,
            registry.get("shopmicro.products.list.duration")
                .timer().count());
    }
}
