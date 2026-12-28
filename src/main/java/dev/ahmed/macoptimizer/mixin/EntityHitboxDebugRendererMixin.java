package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.HitboxOptimization;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public abstract class EntityHitboxDebugRendererMixin {
    @Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$limitDistance(Entity entity, float partialTick, boolean serverEntity, CallbackInfo ci) {
        if (HitboxOptimization.shouldSkip(entity)) {
            ci.cancel();
        }
    }
}
