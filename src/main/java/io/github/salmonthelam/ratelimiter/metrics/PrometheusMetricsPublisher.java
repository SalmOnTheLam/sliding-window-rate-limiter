package io.github.salmonthelam.ratelimiter.metrics;

import java.io.IOException;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.exporter.httpserver.HTTPServer;
import io.prometheus.metrics.instrumentation.jvm.JvmMetrics;
import io.prometheus.metrics.model.registry.PrometheusRegistry;

public class PrometheusMetricsPublisher implements MetricsPublisher {
    
    private final Counter ratelimiterViolationAlerts;

    private final PrometheusRegistry prometheusRegistry;
    private final int port;

    public PrometheusMetricsPublisher(PrometheusRegistry prometheusRegistry, int port) {
        this.prometheusRegistry = prometheusRegistry;
        this.port = port;

        JvmMetrics.builder().register(prometheusRegistry);

        ratelimiterViolationAlerts = Counter.builder()
                .name("ratelimiter_violation_alerts_total")
                .help("Total rate limit violation alerts per user.")
                .labelNames("userId")
                .register(prometheusRegistry);
    }

    public void startHttpServer() throws IOException {
        HTTPServer.builder().port(port).registry(prometheusRegistry).buildAndStart();
    }

    public void incrementRatelimiterViolationAlerts(String userId) {
        ratelimiterViolationAlerts.labelValues(userId).inc();
    }
}
