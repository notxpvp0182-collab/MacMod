package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.ParticleOptimization;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$budget(ParticleOptions options, double x, double y, double z,
                                     double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        if (!ParticleOptimization.allow(options)) {
            cir.setReturnValue(null);
        }
    }
}
