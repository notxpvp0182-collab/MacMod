package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.FPSStabilityEngine;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void macoptimizer$frameStart(boolean renderLevel, CallbackInfo ci) {
        FPSStabilityEngine.onFrameStart();
    }
}
