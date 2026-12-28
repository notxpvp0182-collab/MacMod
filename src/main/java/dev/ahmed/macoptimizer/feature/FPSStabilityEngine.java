package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.FrameTimeTracker;
import net.minecraft.client.Minecraft;

/** Measures real frame-to-frame time and drives the adaptive level once per second. */
public final class FPSStabilityEngine {
    public static final FrameTimeTracker HISTORY = new FrameTimeTracker(600);
    private static final FrameTimeTracker RECENT = new FrameTimeTracker(180);

    private static long lastFrame;
    private static long lastEvaluation;

    private FPSStabilityEngine() {
    }

    public static void onFrameStart() {
        Minecraft client = Minecraft.getInstance();
        MacConfig config = OptimizationManager.config();
        EntityOptimization.onFrameStart();
        BlockOptimization.onFrameStart();

        int userCap = client.options.framerateLimit().get();
        int activeCap = client.getFramerateLimitTracker().getFramerateLimit();
        // Menus, a background window and vanilla's AFK throttle are not performance problems.
        if (client.level == null || client.screen != null || !client.isWindowActive() || activeCap < userCap) {
            lastFrame = 0;
            RECENT.clear();
            BenchmarkRunner.interrupt(client);
            return;
        }

        long now = System.nanoTime();
        if (lastFrame != 0) {
            HISTORY.add(now - lastFrame);
            RECENT.add(now - lastFrame);
            BenchmarkRunner.onFrame(client, now - lastFrame);
        }
        lastFrame = now;

        if (OptimizationManager.benchmark().running()) {
            return;
        }
        if (!config.enabled || !config.adaptive) {
            OptimizationManager.adaptive().reset();
            return;
        }
        if (now - lastEvaluation >= 1_000_000_000L && RECENT.size() >= 30) {
            lastEvaluation = now;
            double targetMillis = 1000.0 / Math.min(config.targetFps, userCap);
            OptimizationManager.adaptive().evaluate(RECENT.percentileMillis(0.95), targetMillis);
        }
    }
}
