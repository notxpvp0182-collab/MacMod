package dev.ahmed.macoptimizer.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lowers the frame rate while the window is not focused. Never raises vanilla's limit. */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void macoptimizer$backgroundLimit(CallbackInfoReturnable<Integer> cir) {
        MacConfig config = OptimizationManager.config();
        if (OptimizationManager.active() && config.backgroundFpsLimit && !Minecraft.getInstance().isWindowActive()) {
            cir.setReturnValue(Math.min(cir.getReturnValueI(), config.backgroundFps));
        }
    }
}
