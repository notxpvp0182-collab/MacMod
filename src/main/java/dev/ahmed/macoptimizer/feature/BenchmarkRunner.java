package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.core.Benchmark;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Connects the benchmark to the game and reports in chat. */
public final class BenchmarkRunner {
    private BenchmarkRunner() {
    }

    public static void start(Minecraft client) {
        if (client.player == null) {
            return;
        }
        OptimizationManager.benchmark().start();
        say(client, "Benchmark started (40 s). Stand still and keep this window in front.");
    }

    public static void onFrame(Minecraft client, long nanos) {
        Benchmark.Result result = OptimizationManager.benchmark().frame(nanos);
        if (result == null) {
            return;
        }
        say(client, format("Limits ON", result.on()));
        say(client, format("Limits OFF", result.off()));
        say(client, "If both match your FPS cap, raise Max Framerate, turn VSync off and run it again.");
    }

    public static void interrupt(Minecraft client) {
        if (OptimizationManager.benchmark().running()) {
            OptimizationManager.benchmark().cancel();
            say(client, "Benchmark cancelled: a menu opened or the window lost focus.");
        }
    }

    private static String format(String label, Benchmark.Stats stats) {
        return String.format(Locale.ROOT, "%s: average %.0f FPS, 1%% low %.0f FPS",
                label, stats.averageFps(), stats.onePercentLowFps());
    }

    private static void say(Minecraft client, String message) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[MacOptimizer] " + message), false);
        }
    }
}
