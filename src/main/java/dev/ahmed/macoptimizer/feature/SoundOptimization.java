package dev.ahmed.macoptimizer.feature;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.RepeatThrottle;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.sounds.SoundSource;

/** Drops extra copies of the same sound at the same block within 50 ms. */
public final class SoundOptimization {
    public static final RepeatThrottle THROTTLE = new RepeatThrottle(50_000_000L);

    private record Key(Object id, SoundSource source, int x, int y, int z) {
    }

    private SoundOptimization() {
    }

    public static boolean allow(SoundInstance sound) {
        MacConfig config = OptimizationManager.config();
        if (!OptimizationManager.active() || !config.soundThrottle) {
            return true;
        }
        if (sound.isLooping() || sound.isRelative() || sound instanceof TickableSoundInstance) {
            return true;
        }
        SoundSource source = sound.getSource();
        if (source == SoundSource.MUSIC || source == SoundSource.RECORDS) {
            return true;
        }
        Key key = new Key(sound.getIdentifier(), source,
                (int) Math.floor(sound.getX()), (int) Math.floor(sound.getY()), (int) Math.floor(sound.getZ()));
        return THROTTLE.allow(key, System.nanoTime(), config.identicalSounds);
    }
}
