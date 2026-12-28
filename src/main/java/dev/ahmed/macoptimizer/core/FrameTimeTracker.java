package dev.ahmed.macoptimizer.core;

import java.util.Arrays;

/** Rolling window of frame durations. Render thread only; allocates nothing after construction. */
public final class FrameTimeTracker {
    private final long[] samples;
    private final long[] scratch;
    private int size;
    private int next;
    private long sum;

    public FrameTimeTracker(int capacity) {
        samples = new long[capacity];
        scratch = new long[capacity];
    }

    public void add(long nanos) {
        if (nanos <= 0) {
            return;
        }
        if (size == samples.length) {
            sum -= samples[next];
        } else {
            size++;
        }
        samples[next] = nanos;
        sum += nanos;
        next = (next + 1) % samples.length;
    }

    public void clear() {
        size = 0;
        next = 0;
        sum = 0;
    }

    public int size() {
        return size;
    }

    public double lastMillis() {
        return size == 0 ? 0 : samples[(next - 1 + samples.length) % samples.length] / 1e6;
    }

    /** Duration of the frame {@code ago} frames before the newest one, or 0 if not recorded. */
    public double sampleMillis(int ago) {
        return ago < 0 || ago >= size ? 0 : samples[Math.floorMod(next - 1 - ago, samples.length)] / 1e6;
    }

    public double averageMillis() {
        return size == 0 ? 0 : sum / (double) size / 1e6;
    }

    /** Nearest-rank percentile; {@code fraction} is in (0, 1]. */
    public double percentileMillis(double fraction) {
        if (size == 0) {
            return 0;
        }
        System.arraycopy(samples, 0, scratch, 0, size);
        Arrays.sort(scratch, 0, size);
        int index = (int) Math.ceil(fraction * size) - 1;
        return scratch[Math.max(0, Math.min(size - 1, index))] / 1e6;
    }

    public static double toFps(double millis) {
        return millis <= 0 ? 0 : 1000.0 / millis;
    }
}
