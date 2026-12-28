package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.TickBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.phys.Vec3;

/** Block entity distance limit and a cap on simultaneous block-destruction effects. */
public final class BlockOptimization {
    public static final TickBudget BREAK_BUDGET = new TickBudget();

    private BlockOptimization() {
    }

    public static boolean shouldSkipBlockEntity(BlockEntity blockEntity) {
        MacConfig config = OptimizationManager.config();
        if (!config.enabled || !config.blockEntityCulling) {
            return false;
        }
        // Beacon beams and end gateways are meant to be seen from far away.
        if (blockEntity instanceof BeaconBlockEntity || blockEntity instanceof TheEndPortalBlockEntity) {
            return false;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.player.isScoping()) {
            return false;
        }
        int limit = OptimizationManager.effective(config.blockEntityDistance, 24);
        Vec3 camera = client.gameRenderer.getMainCamera().position();
        return blockEntity.getBlockPos().distToCenterSqr(camera) > (double) limit * limit;
    }

    public static boolean allowDestroyEffect() {
        MacConfig config = OptimizationManager.config();
        if (!config.enabled || !config.blockBreakLimit) {
            return true;
        }
        return BREAK_BUDGET.tryAcquire(OptimizationManager.effective(config.blockBreaksPerTick, 2));
    }
}
