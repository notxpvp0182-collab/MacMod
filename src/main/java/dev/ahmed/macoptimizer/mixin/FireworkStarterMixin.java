package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.ParticleOptimization;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.particle.FireworkParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkParticles.Starter.class)
public abstract class FireworkStarterMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$budget(double x, double y, double z, double dx, double dy, double dz,
                                     IntList colors, IntList fadeColors, boolean trail, boolean twinkle,
                                     CallbackInfo ci) {
        if (!ParticleOptimization.allowOne()) {
            ci.cancel();
        }
    }
}
