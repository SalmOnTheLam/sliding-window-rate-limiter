package io.github.salmonthelam.ratelimiter.ratelimiting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.salmonthelam.ratelimiter.metrics.MetricsPublisher;

public class SlidingWindowRateLimiterTests {
    
    private static final int maxCalls = 10;
    private static final long windowInMs = 1000;
    private static final String userId = "user";

    private Clock clock;
    private MetricsPublisher metricsPublisher;
    private SlidingWindowRateLimiter slidingWindowRateLimiter;

    @BeforeEach
    public void setUp() {
        clock = mock(Clock.class);
        metricsPublisher = mock(MetricsPublisher.class);
        slidingWindowRateLimiter = new SlidingWindowRateLimiter(maxCalls, windowInMs, clock, metricsPublisher);
    }

    @Test
    public void recordCall_spikeInCallers_alertCountersForUsersAreIncrementedCorrectly() throws InterruptedException {
        //arrange
        var threadCount = 30;
        var callsPerThread = 10;
        var executor = Executors.newFixedThreadPool(threadCount);
        var readyLatch = new CountDownLatch(threadCount);
        var startLatch = new CountDownLatch(1);
        var endLatch = new CountDownLatch(threadCount);
        var allowedCallCount = new AtomicInteger(0);

        //act
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    for (int j = 0; j < callsPerThread; j++) {
                        var wasAllowed = slidingWindowRateLimiter.recordCall(userId);
                        if (wasAllowed) {
                            allowedCallCount.incrementAndGet();
                        }
                    }
                } catch (Exception e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        readyLatch.await();
        startLatch.countDown();
        endLatch.await();
        executor.shutdown();

        //assert
        assertEquals(maxCalls, allowedCallCount.get());
        //of the 300 calls (30 threads doing 10 calls each), the first 10 where accepted but the remaining 290 were rejected
        //the 1st, 11th, 21st, etc. rejected call causes the counter to be incemented
        verify(metricsPublisher, times(29)).incrementRatelimiterViolationAlerts(userId);
    }

    @Test
    public void recordCall_maxCallThresholdIsNotPassed_alertCounterForUserIsNotIncremented() {
        testRecordCall(maxCalls, 0);
    }

    @Test
    public void recordCall_maxCallThresholdIsPassed_alertCounterForUserIsIncremented() {
        testRecordCall(maxCalls+1, 1);
    }

    @Test
    public void recordCall_maxCallThresholdIsPassedButNotMultipleTimes_alertCounterForUserIsIncrementedButNotMultipleTimes() {
        testRecordCall(maxCalls*2, 1);
    }

    @Test
    public void recordCall_maxCallThresholdIsPassedMultipleTimes_alertCounterForUserIsIncrementedMutlipleTimes() {
        testRecordCall((maxCalls*3)+1, 3);
    }

    private void testRecordCall(int callNum, int alertNum) {
        //arrange
        var nowInMs = Instant.now().toEpochMilli();
        when(clock.millis()).thenReturn(nowInMs);

        var allowedCallCount = 0;
        var rejectedCallCount = 0;

        //act
        for (int i = 0; i < callNum; i++) {
            var wasAllowed = slidingWindowRateLimiter.recordCall(userId);
            if (wasAllowed) {
                allowedCallCount += 1;
            } else {
                rejectedCallCount += 1;
            }
        }

        //assert
        verify(metricsPublisher, times(alertNum)).incrementRatelimiterViolationAlerts(userId);
        assertEquals(Math.min(callNum, maxCalls), allowedCallCount); //either all calls were accepted or the max number
        assertEquals(Math.max(0, callNum - maxCalls), rejectedCallCount); //either no calls were rejected or all calls after the max
    }

    @Test
    public void recordCall_oldCallsAreNotCounted_maxCallThresholdIsNotPassed_alertCounterForUserIsNotIncremented() {
        callRecordCallWithOldCallsInMemory(maxCalls, 0);
    }

    @Test
    public void recordCall_oldCallsAreNotCounted_maxCallThresholdIsPassed_alertCounterForUserIsIncremented() {
        callRecordCallWithOldCallsInMemory(maxCalls+1, 1);
    }

    private void callRecordCallWithOldCallsInMemory(int callNum, int alertNum) {
        //arrange
        var now = Instant.now();
        var pastInMs = now.minusMillis(windowInMs*2).toEpochMilli();
        var nowInMs = now.toEpochMilli();
        var pastCallNum = 3;
        //3 calls are old and won't be counted, the other ones are current and will be counted
        when(clock.millis()).thenReturn(pastInMs, pastInMs, pastInMs).thenReturn(nowInMs);

        var allowedCallCount = 0;
        var rejectedCallCount = 0;

        for (int i = 0; i < pastCallNum; i++) {
            var wasAllowed = slidingWindowRateLimiter.recordCall(userId);
            assertEquals(true, wasAllowed);
        }

        //act
        for (int i = 0; i < callNum; i++) {
            var wasAllowed = slidingWindowRateLimiter.recordCall(userId);
            if (wasAllowed) {
                allowedCallCount += 1;
            } else {
                rejectedCallCount += 1;
            }
        }

        //assert
        verify(metricsPublisher, times(alertNum)).incrementRatelimiterViolationAlerts(userId);
        assertEquals(Math.min(callNum, maxCalls), allowedCallCount); //either all calls were accepted or the max number
        assertEquals(Math.max(0, callNum - maxCalls), rejectedCallCount); //either no calls were rejected or all calls after the max
    }

    @Test
    public void recordCall_alertCounterForUserIsResetAfterSuccessfulCall() {
        //arrange
        var maxCalls = 3;
        slidingWindowRateLimiter = new SlidingWindowRateLimiter(maxCalls, windowInMs, clock, metricsPublisher);
        
        var now = Instant.now();
        var pastInMs3 = now.minusMillis(windowInMs*3).toEpochMilli();
        var pastInMs2 = now.minusMillis(windowInMs*2).toEpochMilli();
        var pastInMs1 = now.minusMillis(windowInMs).toEpochMilli();
        var nowInMs = now.toEpochMilli();
        when(clock.millis())
            .thenReturn(pastInMs3, pastInMs3, pastInMs3, pastInMs3)
            .thenReturn(pastInMs2, pastInMs2, pastInMs2, pastInMs2)
            .thenReturn(pastInMs1, pastInMs1, pastInMs1, pastInMs1)
            .thenReturn(nowInMs);

        //act
        for (int i = 0; i < (maxCalls*4)+1; i++) {
            slidingWindowRateLimiter.recordCall(userId);
        }

        //assert
        verify(metricsPublisher, times(3)).incrementRatelimiterViolationAlerts(userId);
    }

    @Test
    public void recordCall_differentUserCallsAreNotConflated() {
        //arrange
        var otherUserId = "otherUser";
        var nowInMs = Instant.now().toEpochMilli();
        when(clock.millis()).thenReturn(nowInMs);

        //act
        for (int i = 0; i < maxCalls; i++) {
            slidingWindowRateLimiter.recordCall(userId);
            slidingWindowRateLimiter.recordCall(otherUserId);
        }
        slidingWindowRateLimiter.recordCall(otherUserId);

        //assert
        verify(metricsPublisher, times(0)).incrementRatelimiterViolationAlerts(userId);
        verify(metricsPublisher, times(1)).incrementRatelimiterViolationAlerts(otherUserId);
    }
}
