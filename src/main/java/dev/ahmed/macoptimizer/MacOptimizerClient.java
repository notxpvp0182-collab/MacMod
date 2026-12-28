package dev.ahmed.macoptimizer;

import dev.ahmed.macoptimizer.feature.BlockOptimization;
import dev.ahmed.macoptimizer.feature.KeyControls;
import dev.ahmed.macoptimizer.feature.ParticleOptimization;
import dev.ahmed.macoptimizer.feature.PerformanceMonitor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public final class MacOptimizerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        OptimizationManager.config();
        KeyControls.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ParticleOptimization.BUDGET.reset();
            BlockOptimization.BREAK_BUDGET.reset();
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("macoptimizer", "performance_monitor"),
                PerformanceMonitor::render);
    }
}
