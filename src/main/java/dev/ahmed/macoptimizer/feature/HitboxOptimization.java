package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Limits how far F3+B hitboxes are drawn. */
public final class HitboxOptimization {
    private HitboxOptimization() {
    }

    public static boolean shouldSkip(Entity entity) {
        MacConfig config = OptimizationManager.config();
        if (!OptimizationManager.active() || !config.hitboxCulling) {
            return false;
        }
        int limit = OptimizationManager.effective(config.hitboxDistance, 16);
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().position();
        return entity.distanceToSqr(camera.x, camera.y, camera.z) > (double) limit * limit;
    }
}
