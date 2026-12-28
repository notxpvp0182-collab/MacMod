package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Distance limits for entity rendering. Rendering only: ticking, AI and hitboxes used by
 * gameplay are untouched. Frustum culling is vanilla's and section culling is Sodium's.
 */
public final class EntityOptimization {
    private static int skipped;
    private static int skippedLastFrame;

    private static final Long2IntOpenHashMap MOB_CELLS = new Long2IntOpenHashMap();
    private static final Long2IntOpenHashMap ITEM_CELLS = new Long2IntOpenHashMap();

    private EntityOptimization() {
    }

    public static boolean shouldSkip(Entity entity, double camX, double camY, double camZ) {
        MacConfig config = OptimizationManager.config();
        if (!OptimizationManager.active()) {
            return false;
        }

        // Players, vehicles, projectiles and display entities are never limited.
        boolean mob = entity instanceof Mob;
        boolean item = entity instanceof ItemEntity || entity instanceof ExperienceOrb;
        int limit;
        if (mob) {
            limit = OptimizationManager.effective(config.mobDistance, 32);
        } else if (item) {
            limit = OptimizationManager.effective(config.itemDistance, 16);
        } else if (entity instanceof ArmorStand && !entity.isCustomNameVisible()) {
            limit = OptimizationManager.effective(config.armorStandDistance, 16);
        } else if (entity instanceof ItemFrame || entity instanceof Painting) {
            limit = OptimizationManager.effective(config.decorationDistance, 16);
        } else {
            return false;
        }

        if (config.entityDistanceCulling && entity.distanceToSqr(camX, camY, camZ) > (double) limit * limit) {
            if (isExempt(entity)) {
                return false;
            }
            skipped++;
            return true;
        }

        // Entities piled into one block overlap, so only the first few are worth drawing.
        if (config.crowdLimit && (mob || item) && !entity.hasCustomName() && !isExempt(entity)) {
            Long2IntOpenHashMap cells = mob ? MOB_CELLS : ITEM_CELLS;
            int alreadyDrawn = cells.addTo(entity.blockPosition().asLong(), 1);
            int max = OptimizationManager.effective(mob ? config.mobsPerBlock : config.itemsPerBlock, 4);
            if (alreadyDrawn >= max) {
                skipped++;
                return true;
            }
        }
        return false;
    }

    private static boolean isExempt(Entity entity) {
        // Bosses and very large mobs stay visible.
        if (entity.getType() == EntityType.WITHER || entity.getBbWidth() >= 3 || entity.getBbHeight() >= 4) {
            return true;
        }
        Minecraft client = Minecraft.getInstance();
        return client.shouldEntityAppearGlowing(entity)
                || (client.player != null && (client.player.isScoping() || client.player.getRootVehicle() == entity));
    }

    /** Drops distant mob name tags before they are laid out and drawn. Players and holograms keep theirs. */
    public static void limitNameTag(Entity entity, EntityRenderState state) {
        MacConfig config = OptimizationManager.config();
        if (!OptimizationManager.active() || !config.nameTagCulling || state.nameTag == null) {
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
        MOB_CELLS.clear();
        ITEM_CELLS.clear();
    }

    public static int skippedLastFrame() {
        return skippedLastFrame;
    }
}
