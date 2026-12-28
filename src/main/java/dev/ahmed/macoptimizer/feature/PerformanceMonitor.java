package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.FrameTimeTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Small HUD overlay. Text is rebuilt twice a second, not every frame. */
public final class PerformanceMonitor {
    private static final List<String> LINES = new ArrayList<>();
    private static long lastRefresh;

    private PerformanceMonitor() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (!OptimizationManager.config().monitor || client.level == null || client.options.hideGui
                || client.getDebugOverlay().showDebugScreen()) {
            return;
        }
        long now = System.nanoTime();
        if (now - lastRefresh >= 500_000_000L) {
            lastRefresh = now;
            refresh(client);
        }
        int y = 4;
        for (String line : LINES) {
            graphics.drawString(client.font, line, 4, y, 0xFFFFFFFF);
            y += 10;
        }
        drawGraph(graphics, y + 2);
    }

    /** One pixel column per frame, newest on the right. Height is the frame time in milliseconds. */
    private static void drawGraph(GuiGraphics graphics, int top) {
        int width = 120;
        int height = 40;
        graphics.fill(4, top, 4 + width, top + height, 0x80000000);
        for (int ago = 0; ago < width; ago++) {
            double millis = FPSStabilityEngine.HISTORY.sampleMillis(ago);
            int bar = (int) Math.min(height, Math.round(millis));
            int color = millis <= 18 ? 0xFF55FF55 : millis <= 34 ? 0xFFFFFF55 : 0xFFFF5555;
            int x = 4 + width - 1 - ago;
            graphics.fill(x, top + height - bar, x + 1, top + height, color);
        }
    }

    private static void refresh(Minecraft client) {
        MacConfig config = OptimizationManager.config();
        FrameTimeTracker frames = FPSStabilityEngine.HISTORY;
        Runtime runtime = Runtime.getRuntime();
        int entities = 0;
        for (Entity ignored : client.level.entitiesForRendering()) {
            entities++;
        }

        LINES.clear();
        LINES.add(String.format(Locale.ROOT, "FPS %.0f | average %.0f | 1%% low %.0f",
                FrameTimeTracker.toFps(frames.lastMillis()),
                FrameTimeTracker.toFps(frames.averageMillis()),
                FrameTimeTracker.toFps(frames.percentileMillis(0.99))));
        LINES.add(String.format(Locale.ROOT, "Frame %.1f ms | 95th percentile %.1f ms",
                frames.averageMillis(), frames.percentileMillis(0.95)));
        LINES.add(String.format(Locale.ROOT, "Memory %d / %d MB",
                (runtime.totalMemory() - runtime.freeMemory()) >> 20, runtime.maxMemory() >> 20));
        LINES.add("Entities " + entities + " (skipped last frame: " + EntityOptimization.skippedLastFrame() + ")");
        LINES.add("Particles " + client.particleEngine.countParticles()
                + " | block entities skipped: " + BlockOptimization.skippedLastFrame());
        LINES.add("Refused: particles " + ParticleOptimization.BUDGET.drainRejected()
                + ", break effects " + BlockOptimization.BREAK_BUDGET.drainRejected()
                + ", sounds " + SoundOptimization.THROTTLE.drainRejected());

        String status;
        if (!config.enabled) {
            status = "off";
        } else if (!config.adaptive) {
            status = "manual limits";
        } else {
            status = "automatic, level " + OptimizationManager.adaptive().level() + " of 3";
        }
        LINES.add("Optimization: " + status);
    }
}
