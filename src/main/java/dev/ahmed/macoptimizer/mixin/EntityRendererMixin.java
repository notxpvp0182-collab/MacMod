package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.EntityOptimization;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$limitDistance(T entity, Frustum frustum, double camX, double camY, double camZ,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (EntityOptimization.shouldSkip(entity, camX, camY, camZ)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void macoptimizer$limitNameTag(T entity, float partialTick, CallbackInfoReturnable<S> cir) {
        EntityOptimization.limitNameTag(entity, cir.getReturnValue());
    }
}
