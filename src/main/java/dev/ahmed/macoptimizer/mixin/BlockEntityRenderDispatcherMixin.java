package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.BlockOptimization;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$limitDistance(BlockEntity blockEntity, float partialTick,
                                            ModelFeatureRenderer.CrumblingOverlay crumbling,
                                            CallbackInfoReturnable<BlockEntityRenderState> cir) {
        // A block being broken is always drawn so its crack overlay stays visible.
        if (crumbling == null && BlockOptimization.shouldSkipBlockEntity(blockEntity)) {
            cir.setReturnValue(null);
        }
    }
}
