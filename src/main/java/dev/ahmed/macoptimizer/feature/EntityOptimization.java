package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Distance limits for entity rendering. Rendering only: ticking, AI and hitboxes used by
 * gameplay are untouched. Frustum culling is vanilla's and section culling is Sodium's.
 */
public final class EntityOptimization {
    private static int skipped;
    private static int skippedLastFrame;

    private EntityOptimization() {
    }

    public static boolean shouldSkip(Entity entity, double camX, double camY, double camZ) {
        MacConfig config = OptimizationManager.config();
        if (!config.enabled || !config.entityDistanceCulling) {
            return false;
        }

        // Players, vehicles, projectiles and display entities are never limited.
        int limit;
        if (entity instanceof Mob) {
            limit = OptimizationManager.effective(config.mobDistance, 32);
        } else if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            limit = OptimizationManager.effective(config.itemDistance, 16);
        } else if (entity instanceof ArmorStand && !entity.isCustomNameVisible()) {
            limit = OptimizationManager.effective(config.armorStandDistance, 16);
        } else {
            return false;
        }

        if (entity.distanceToSqr(camX, camY, camZ) <= (double) limit * limit) {
            return false;
        }

        // Bosses and very large mobs stay visible.
        if (entity.getType() == EntityType.WITHER || entity.getBbWidth() >= 3 || entity.getBbHeight() >= 4) {
            return false;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.shouldEntityAppearGlowing(entity)) {
            return false;
        }
        if (client.player != null && (client.player.isScoping() || client.player.getRootVehicle() == entity)) {
            return false;
        }

        skipped++;
        return true;
    }

    /** Drops distant mob name tags before they are laid out and drawn. Players and holograms keep theirs. */
    public static void limitNameTag(Entity entity, EntityRenderState state) {
        MacConfig config = OptimizationManager.config();
        if (!config.enabled || !config.nameTagCulling || state.nameTag == null) {
            return;
        }
        if (entity instanceof Player || entity instanceof ArmorStand) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.player.isScoping()) {
            return;
        }
        int limit = OptimizationManager.effective(config.nameTagDistance, 16);
        if (state.distanceToCameraSq > (double) limit * limit) {
            state.nameTag = null;
        }
    }

    public static void onFrameStart() {
        skippedLastFrame = skipped;
        skipped = 0;
    }

    public static int skippedLastFrame() {
        return skippedLastFrame;
    }
}
