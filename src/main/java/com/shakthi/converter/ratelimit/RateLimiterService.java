package com.shakthi.converter.ratelimit;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private final ConcurrentHashMap<Long, SlidingWindowLimiter> limiters = new ConcurrentHashMap<>();
    public boolean allow(Long userId){
        SlidingWindowLimiter limiter = limiters.computeIfAbsent(userId, id -> new SlidingWindowLimiter(5,10_000));
        return limiter.allowRequest(System.currentTimeMillis());
    }

}
