package io.github.salmonthelam.ratelimiter.ratelimiting;

import java.util.ArrayDeque;
import java.util.Deque;

public class UserState {
    
    private final Deque<Long> acceptedCalls = new ArrayDeque<Long>();

    private long consecutiveRejectedCallsCount = 0;

    public Deque<Long> getAcceptedCalls() {
        return acceptedCalls;
    }

    public long getConsecutiveRejectedCallsCount() {
        return consecutiveRejectedCallsCount;
    }

    public void incrementConsecutiveRejectedCallsCount() {
        consecutiveRejectedCallsCount += 1;
    }

    public void resetConsecutiveRejectedCallsCount() {
        consecutiveRejectedCallsCount = 0;
    }
}
