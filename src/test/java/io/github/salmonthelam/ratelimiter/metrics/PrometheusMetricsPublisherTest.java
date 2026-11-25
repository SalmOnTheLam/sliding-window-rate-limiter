package io.github.salmonthelam.ratelimiter.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.prometheus.metrics.model.registry.PrometheusRegistry;
import io.prometheus.metrics.model.snapshots.CounterSnapshot;

public class PrometheusMetricsPublisherTest {
    
    private PrometheusRegistry prometheusRegistry;
    private PrometheusMetricsPublisher prometheusMetricsPublisher;

    @BeforeEach
    public void setUp() throws IOException {
        prometheusRegistry = new PrometheusRegistry();
        prometheusMetricsPublisher = new PrometheusMetricsPublisher(prometheusRegistry, 0);
    }

    @Test
    public void incrementRatelimiterViolationAlerts_incrementsTheCounterForTheUser() {
        //arrange
        var userId1 = "alice";
        var userId2 = "bob";
        var userId3 = "claire";

        //act
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId3);
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId2);
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId1);
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId3);
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId2);
        prometheusMetricsPublisher.incrementRatelimiterViolationAlerts(userId3);

        //assert
        var snapshot = (CounterSnapshot) prometheusRegistry.scrape().stream()
            .filter(s -> s.getMetadata().getName().equals("ratelimiter_violation_alerts")) //the _total in the name is stripped by Prometheus
            .findFirst()
            .orElseThrow();

        assertEquals(1.00, getCountFor(snapshot, userId1));
        assertEquals(2.00, getCountFor(snapshot, userId2));
        assertEquals(3.00, getCountFor(snapshot, userId3));
    }

    private double getCountFor(CounterSnapshot counterSnapshot, String userId) {
        return counterSnapshot.getDataPoints().stream()
            .filter(dp -> dp.getLabels().get("userId").equals(userId))
            .findFirst()
            .orElseThrow()
            .getValue();
    }
}
