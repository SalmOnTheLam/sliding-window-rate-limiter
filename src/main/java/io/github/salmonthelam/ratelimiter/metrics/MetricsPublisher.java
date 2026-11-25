package io.github.salmonthelam.ratelimiter.metrics;

public interface MetricsPublisher {
    
    public void incrementRatelimiterViolationAlerts(String userId);
}
