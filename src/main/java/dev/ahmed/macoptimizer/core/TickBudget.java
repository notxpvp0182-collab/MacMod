package dev.ahmed.macoptimizer.core;

/** A counter that allows at most N actions between resets. Client thread only. */
public final class TickBudget {
    private int used;
    private long rejected;

    public boolean tryAcquire(int limit) {
        if (used >= limit) {
            rejected++;
            return false;
        }
        used++;
        return true;
    }

    public void reset() {
        used = 0;
    }

    /** Returns the number of rejections since the previous call. */
    public long drainRejected() {
        long result = rejected;
        rejected = 0;
        return result;
    }
}
