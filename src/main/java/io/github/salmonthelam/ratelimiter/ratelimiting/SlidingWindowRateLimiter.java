package io.github.salmonthelam.ratelimiter.ratelimiting;

import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;

import io.github.salmonthelam.ratelimiter.metrics.MetricsPublisher;

public class SlidingWindowRateLimiter implements RateLimiter {
    
    private final ConcurrentHashMap<String, UserState> userStates = new ConcurrentHashMap<String, UserState>();

    private final int maxCallsInWindow;
    private final long windowInMilliseconds;
    private final Clock clock;
    private final MetricsPublisher metricsPublisher;

    public SlidingWindowRateLimiter(int maxCallsInWindow, long windowInMilliseconds, Clock clock, MetricsPublisher metricsPublisher) {
        this.maxCallsInWindow = maxCallsInWindow;
        this.windowInMilliseconds = windowInMilliseconds;
        this.clock = clock;
        this.metricsPublisher = metricsPublisher;
    }

    public boolean recordCall(String userId) {
        var nowInMilliseconds = clock.millis();
        var cutoff = nowInMilliseconds - windowInMilliseconds;

        var userState = userStates.computeIfAbsent(userId, k -> new UserState());

        synchronized(userState) {
            while (!userState.getAcceptedCalls().isEmpty() && userState.getAcceptedCalls().peek() <= cutoff) {
                userState.getAcceptedCalls().remove();            
            }

            if (userState.getAcceptedCalls().size() >= maxCallsInWindow) {
                userState.incrementConsecutiveRejectedCallsCount();
                if (userState.getConsecutiveRejectedCallsCount() % maxCallsInWindow == 1) {
                    metricsPublisher.incrementRatelimiterViolationAlerts(userId);
                }
                return false;
            }

            userState.getAcceptedCalls().add(nowInMilliseconds);
            userState.resetConsecutiveRejectedCallsCount();
            return true;
        }
    }
}
