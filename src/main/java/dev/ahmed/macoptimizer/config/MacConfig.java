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

    public boolean crowdLimit = true;
    public int mobsPerBlock = 8;
    public int itemsPerBlock = 8;
    public int decorationDistance = 48;

    public boolean backgroundFpsLimit = true;
    public int backgroundFps = 15;

    /** macOS only, read once when the window is created. */
    public boolean halfResolution = false;

    public enum Preset { BALANCED, PERFORMANCE, MAX_FPS }

    /** Sets every limit. General, monitor and background settings are left as the player chose them. */
    public void applyPreset(Preset preset) {
        MacConfig defaults = new MacConfig();
        entityDistanceCulling = nameTagCulling = hitboxCulling = blockEntityCulling = true;
        particleLimit = blockBreakLimit = soundThrottle = crowdLimit = true;
        boolean max = preset == Preset.MAX_FPS;
        boolean balanced = preset == Preset.BALANCED;
        mobDistance = balanced ? defaults.mobDistance : max ? 32 : 48;
        itemDistance = balanced ? defaults.itemDistance : max ? 16 : 24;
        armorStandDistance = balanced ? defaults.armorStandDistance : max ? 16 : 32;
        decorationDistance = balanced ? defaults.decorationDistance : max ? 16 : 32;
        nameTagDistance = balanced ? defaults.nameTagDistance : max ? 16 : 24;
        hitboxDistance = balanced ? defaults.hitboxDistance : max ? 16 : 24;
        blockEntityDistance = balanced ? defaults.blockEntityDistance : max ? 16 : 32;
        particlesPerTick = balanced ? defaults.particlesPerTick : max ? 100 : 300;
        blockBreaksPerTick = balanced ? defaults.blockBreaksPerTick : max ? 2 : 4;
        identicalSounds = balanced ? defaults.identicalSounds : max ? 2 : 3;
        mobsPerBlock = balanced ? defaults.mobsPerBlock : max ? 4 : 6;
        itemsPerBlock = balanced ? defaults.itemsPerBlock : max ? 4 : 6;
        halfResolution = max;
    }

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
        mobsPerBlock = snap(mobsPerBlock, 2, 32, 1);
        itemsPerBlock = snap(itemsPerBlock, 2, 32, 1);
        decorationDistance = snap(decorationDistance, 16, 96, 8);
        backgroundFps = snap(backgroundFps, 5, 60, 5);
        return this;
    }

    static int snap(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        return min + Math.round((clamped - min) / (float) step) * step;
    }
}
