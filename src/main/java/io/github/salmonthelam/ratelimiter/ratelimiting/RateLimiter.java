package io.github.salmonthelam.ratelimiter.ratelimiting;

public interface RateLimiter {
    
    public boolean recordCall(String userId);
}
