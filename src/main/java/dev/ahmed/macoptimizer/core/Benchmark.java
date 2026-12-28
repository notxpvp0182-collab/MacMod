package dev.ahmed.macoptimizer.core;

/** Times the same scene with limits on and then off. Each half starts with a warm-up that is not measured. */
public final class Benchmark {
    public record Stats(double averageFps, double onePercentLowFps, int frames) {
    }

    public record Result(Stats on, Stats off) {
    }

    private enum Phase { IDLE, WARMUP_ON, MEASURE_ON, WARMUP_OFF, MEASURE_OFF }

    private final long warmupNanos;
    private final long measureNanos;
    private final FrameTimeTracker frames = new FrameTimeTracker(20_000);
    private Phase phase = Phase.IDLE;
    private long elapsed;
    private Stats onStats;

    public Benchmark(long warmupNanos, long measureNanos) {
        this.warmupNanos = warmupNanos;
        this.measureNanos = measureNanos;
    }

    public void start() {
        enter(Phase.WARMUP_ON);
        onStats = null;
    }

    public void cancel() {
        enter(Phase.IDLE);
    }

    public boolean running() {
        return phase != Phase.IDLE;
    }

    public boolean optimizationsOn() {
        return phase == Phase.WARMUP_ON || phase == Phase.MEASURE_ON;
    }

    /** Feeds one frame. Returns the result on the frame that finishes the run, otherwise null. */
    public Result frame(long nanos) {
        if (phase == Phase.IDLE) {
            return null;
        }
        elapsed += nanos;
        boolean measuring = phase == Phase.MEASURE_ON || phase == Phase.MEASURE_OFF;
        if (measuring) {
            frames.add(nanos);
        }
        if (elapsed < (measuring ? measureNanos : warmupNanos)) {
            return null;
        }
        switch (phase) {
            case WARMUP_ON -> enter(Phase.MEASURE_ON);
            case MEASURE_ON -> {
                onStats = stats();
                enter(Phase.WARMUP_OFF);
            }
            case WARMUP_OFF -> enter(Phase.MEASURE_OFF);
            default -> {
                Result result = new Result(onStats, stats());
                enter(Phase.IDLE);
                return result;
            }
        }
        return null;
    }

    private void enter(Phase next) {
        phase = next;
        elapsed = 0;
        frames.clear();
    }

    private Stats stats() {
        return new Stats(FrameTimeTracker.toFps(frames.averageMillis()),
                FrameTimeTracker.toFps(frames.percentileMillis(0.99)), frames.size());
    }
}
