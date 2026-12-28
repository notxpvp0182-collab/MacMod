package dev.ahmed.macoptimizer.core;

import java.util.HashMap;
import java.util.Map;

/** Allows at most N identical events per time window. The map is emptied every window, so it cannot grow. */
public final class RepeatThrottle {
    private final long windowNanos;
    private final Map<Object, Integer> counts = new HashMap<>();
    private long windowStart;
    private long rejected;

    public RepeatThrottle(long windowNanos) {
        this.windowNanos = windowNanos;
    }

    public synchronized boolean allow(Object key, long nowNanos, int max) {
        if (nowNanos - windowStart >= windowNanos) {
            counts.clear();
            windowStart = nowNanos;
        }
        int count = counts.getOrDefault(key, 0);
        if (count >= max) {
            rejected++;
            return false;
        }
        counts.put(key, count + 1);
        return true;
    }

    public synchronized long drainRejected() {
        long result = rejected;
        rejected = 0;
        return result;
    }
}
