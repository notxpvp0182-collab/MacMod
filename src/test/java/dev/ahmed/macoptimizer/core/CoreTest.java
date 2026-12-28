package dev.ahmed.macoptimizer.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CoreTest {
    private static final long MS = 1_000_000L;
    private static final double TARGET = 1000.0 / 60;

    private static void run(AdaptiveController controller, int seconds, double p95) {
        for (int i = 0; i < seconds; i++) {
            controller.evaluate(p95, TARGET);
        }
    }

    @Test
    public void trackerKeepsOnlyTheNewestSamples() {
        FrameTimeTracker tracker = new FrameTimeTracker(4);
        for (int i = 1; i <= 6; i++) {
            tracker.add(i * MS);
        }
        assertEquals(4, tracker.size());
        assertEquals(4.5, tracker.averageMillis(), 1e-9);
        assertEquals(6.0, tracker.percentileMillis(0.99), 1e-9);
        assertEquals(4.0, tracker.percentileMillis(0.5), 1e-9);
        assertEquals(6.0, tracker.lastMillis(), 1e-9);
    }

    @Test
    public void emptyTrackerReportsZero() {
        FrameTimeTracker tracker = new FrameTimeTracker(4);
        assertEquals(0, tracker.averageMillis(), 0);
        assertEquals(0, tracker.percentileMillis(0.95), 0);
        assertEquals(0, FrameTimeTracker.toFps(0), 0);
    }

    @Test
    public void oneSpikeDoesNotChangeTheLevel() {
        AdaptiveController controller = new AdaptiveController();
        run(controller, 1, 80);
        run(controller, 5, TARGET);
        assertEquals(0, controller.level());
    }

    @Test
    public void sustainedSlownessRaisesTheLevelUpToTheMaximum() {
        AdaptiveController controller = new AdaptiveController();
        run(controller, 3, 40);
        assertEquals(1, controller.level());
        run(controller, 100, 40);
        assertEquals(AdaptiveController.MAX_LEVEL, controller.level());
    }

    @Test
    public void aFrameCappedGameCanStillRecover() {
        AdaptiveController controller = new AdaptiveController();
        run(controller, 3, 40);
        run(controller, 40, 17.5);
        assertEquals(0, controller.level());
    }

    @Test
    public void failedRecoveryMakesTheNextOneSlower() {
        AdaptiveController controller = new AdaptiveController();
        run(controller, 3, 40);
        run(controller, 20, TARGET);
        assertEquals(0, controller.level());
        run(controller, 8, 40);
        assertEquals(1, controller.level());
        run(controller, 25, TARGET);
        assertEquals(1, controller.level());
        run(controller, 20, TARGET);
        assertEquals(0, controller.level());
    }

    @Test
    public void limitsAreNeverRaisedAboveTheUserValue() {
        AdaptiveController controller = new AdaptiveController();
        assertEquals(64, controller.apply(64, 32));
        run(controller, 100, 40);
        assertEquals(35, controller.apply(64, 32));
        assertEquals(32, controller.apply(48, 32));
        assertEquals(8, controller.apply(8, 16));
    }

    @Test
    public void budgetRefillsOnReset() {
        TickBudget budget = new TickBudget();
        assertTrue(budget.tryAcquire(1));
        assertFalse(budget.tryAcquire(1));
        assertEquals(1, budget.drainRejected());
        assertEquals(0, budget.drainRejected());
        budget.reset();
        assertTrue(budget.tryAcquire(1));
    }

    @Test
    public void throttleLimitsIdenticalKeysPerWindow() {
        RepeatThrottle throttle = new RepeatThrottle(50 * MS);
        long start = 1_000 * MS;
        assertTrue(throttle.allow("a", start, 2));
        assertTrue(throttle.allow("a", start, 2));
        assertFalse(throttle.allow("a", start + MS, 2));
        assertTrue(throttle.allow("b", start + MS, 2));
        assertTrue(throttle.allow("a", start + 60 * MS, 2));
    }

    @Test
    public void benchmarkMeasuresLimitsOnThenOff() {
        Benchmark benchmark = new Benchmark(100 * MS, 200 * MS);
        benchmark.start();
        Benchmark.Result result = null;
        int onFrames = 0;
        for (int i = 0; i < 1000 && result == null; i++) {
            boolean on = benchmark.optimizationsOn();
            if (on) {
                onFrames++;
            }
            result = benchmark.frame((on ? 10 : 20) * MS);
        }
        assertEquals(30, onFrames);
        assertEquals(100, result.on().averageFps(), 1e-6);
        assertEquals(50, result.off().averageFps(), 1e-6);
        assertEquals(20, result.on().frames());
        assertEquals(10, result.off().frames());
        assertFalse(benchmark.running());
    }

    @Test
    public void cancelledBenchmarkReportsNothing() {
        Benchmark benchmark = new Benchmark(MS, MS);
        benchmark.start();
        benchmark.cancel();
        assertTrue(benchmark.frame(10 * MS) == null);
        assertFalse(benchmark.optimizationsOn());
    }

    @Test
    public void trackerReturnsSamplesByAge() {
        FrameTimeTracker tracker = new FrameTimeTracker(3);
        for (int i = 1; i <= 4; i++) {
            tracker.add(i * MS);
        }
        assertEquals(4.0, tracker.sampleMillis(0), 1e-9);
        assertEquals(2.0, tracker.sampleMillis(2), 1e-9);
        assertEquals(0, tracker.sampleMillis(3), 0);
    }
}
