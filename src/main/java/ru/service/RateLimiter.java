package ru.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class RateLimiter {
    private final int maxRequests;
    private final Duration window;
    private final Queue<Instant> timestamps = new ConcurrentLinkedQueue<>();

    public RateLimiter(int maxRequests, Duration window) {
        this.maxRequests = maxRequests;
        this.window = window;
    }

    public void acquire() throws InterruptedException {
        while (true) {
            cleanup();
            if (timestamps.size() < maxRequests) {
                timestamps.offer(Instant.now());
                return;
            }
            Thread.sleep(1);
        }
    }

    private void cleanup() {
        Instant now = Instant.now();
        timestamps.removeIf(ts -> Duration.between(ts, now).compareTo(window) > 0);
    }
}
