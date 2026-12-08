package com.shakthi.converter.ratelimit;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowLimiter {
    public static void main(String[] args) {
        SlidingWindowLimiter limiter = new SlidingWindowLimiter(3, 10);
        long[] times = {1,2,3,100};
        for(long t : times){
            System.out.println("t = " + t + "->" + limiter.allowRequest(t));
        }
    }
    private final int limit;
    private final int windowSize;
    private final Deque<Long> window = new ArrayDeque<Long>();

    public SlidingWindowLimiter(int limit, int windowSize){
        this.limit = limit;
        this.windowSize = windowSize;
    }
    public synchronized boolean allowRequest(long now){
        while(!window.isEmpty() && now - window.peekFirst() >= windowSize){
            window.removeFirst();
        }
        if(window.size() < limit){
            window.add(now);
            return true;
        }

        return false;
    }
}
