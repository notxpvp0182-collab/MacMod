package dev.ahmed.macoptimizer.config;

/** Persisted settings. Field initialisers are the defaults, chosen for a dual-core laptop. */
public final class MacConfig {
    public boolean enabled = true;
    public boolean adaptive = true;
    public int targetFps = 60;
    public boolean monitor = false;

    public boolean entityDistanceCulling = true;
    public int mobDistance = 64;
    public int itemDistance = 32;
    public int armorStandDistance = 48;

    public boolean nameTagCulling = true;
    public int nameTagDistance = 40;

    public boolean hitboxCulling = true;
    public int hitboxDistance = 32;

    public boolean blockEntityCulling = true;
    public int blockEntityDistance = 48;

    public boolean particleLimit = true;
    public int particlesPerTick = 500;

    public boolean blockBreakLimit = true;
    public int blockBreaksPerTick = 8;

    public boolean soundThrottle = true;
    public int identicalSounds = 4;

    /** Brings hand-edited or outdated values back into the ranges the sliders accept. */
    public MacConfig sanitize() {
        targetFps = snap(targetFps, 30, 120, 5);
        mobDistance = snap(mobDistance, 32, 128, 8);
        itemDistance = snap(itemDistance, 16, 96, 8);
        armorStandDistance = snap(armorStandDistance, 16, 96, 8);
        nameTagDistance = snap(nameTagDistance, 16, 64, 8);
        hitboxDistance = snap(hitboxDistance, 8, 128, 8);
        blockEntityDistance = snap(blockEntityDistance, 16, 64, 8);
        particlesPerTick = snap(particlesPerTick, 100, 2000, 100);
        blockBreaksPerTick = snap(blockBreaksPerTick, 1, 64, 1);
        identicalSounds = snap(identicalSounds, 1, 16, 1);
        return this;
    }

    static int snap(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        return min + Math.round((clamped - min) / (float) step) * step;
    }
}
