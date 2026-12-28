package dev.ahmed.macoptimizer.mixin;

import dev.ahmed.macoptimizer.feature.BlockOptimization;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "addDestroyBlockEffect", at = @At("HEAD"), cancellable = true)
    private void macoptimizer$budget(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!BlockOptimization.allowDestroyEffect()) {
            ci.cancel();
        }
    }
}
