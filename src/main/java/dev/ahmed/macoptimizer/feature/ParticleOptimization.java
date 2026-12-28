package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.TickBudget;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/**
 * Caps how many particles may be created in one tick, which flattens the spikes from mass
 * explosions and fireworks. Vanilla already limits ordinary particles by distance.
 */
public final class ParticleOptimization {
    public static final TickBudget BUDGET = new TickBudget();

    private ParticleOptimization() {
    }

    public static boolean allow(ParticleOptions options) {
        // Vanilla's firework code uses the returned particle without a null check.
        // Fireworks are limited in FireworkStarterMixin instead.
        if (options.getType() == ParticleTypes.FIREWORK || options.getType() == ParticleTypes.FLASH) {
            return true;
        }
        return allowOne();
    }

    public static boolean allowOne() {
        MacConfig config = OptimizationManager.config();
        if (!OptimizationManager.active() || !config.particleLimit) {
            return true;
        }
        return BUDGET.tryAcquire(OptimizationManager.effective(config.particlesPerTick, 100));
    }
}
