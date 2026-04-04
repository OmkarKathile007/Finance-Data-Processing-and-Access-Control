package com.project.finance.service;


//package com.zorvyn.finance.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private static final int MAX_REQUESTS = 10;
    private static final long WINDOW_TIME_MS = 60000; // 1 minute

    // Thread-safe map to store the request history. Key = userId or IP address
    private final ConcurrentHashMap<String, RateLimitInfo> requestTracker = new ConcurrentHashMap<>();

    public boolean isAllowed(String key) {
        long currentTime = System.currentTimeMillis();

        // compute() ensures thread-safety if multiple requests hit at the exact same millisecond
        RateLimitInfo info = requestTracker.compute(key, (k, currentInfo) -> {
            // If new user OR the 1-minute window has passed -> reset their bucket
            if (currentInfo == null || (currentTime - currentInfo.windowStartTime) > WINDOW_TIME_MS) {
                return new RateLimitInfo(currentTime, 1);
            }

            // Otherwise, they are still in their 1-minute window -> increment count
            currentInfo.count++;
            return currentInfo;
        });

        // Return true if they are under or equal to the limit
        return info.count <= MAX_REQUESTS;
    }

    // Simple inner class to hold the timestamp and count
    private static class RateLimitInfo {
        long windowStartTime;
        int count;

        RateLimitInfo(long windowStartTime, int count) {
            this.windowStartTime = windowStartTime;
            this.count = count;
        }
    }
}