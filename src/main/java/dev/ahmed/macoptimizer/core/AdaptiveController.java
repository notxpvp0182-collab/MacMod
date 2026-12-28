package dev.ahmed.macoptimizer.core;

/**
 * Picks a reduction level from 95th-percentile frame time. Evaluate once per second.
 * Oscillation is prevented by a gap between the two thresholds, a cooldown after every
 * change, and a longer wait before relaxing if the last relaxation had to be undone.
 */
public final class AdaptiveController {
    public static final int MAX_LEVEL = 3;

    static final double SLOW_FACTOR = 1.35;
    static final double CALM_FACTOR = 1.10;
    static final int SLOW_NEEDED = 3;
    static final int BASE_CALM_NEEDED = 15;
    static final int MAX_CALM_NEEDED = 120;
    static final int COOLDOWN = 5;

    private static final double[] SCALES = {1.0, 0.85, 0.7, 0.55};

    private int level;
    private int slowStreak;
    private int calmStreak;
    private int cooldown;
    private int calmNeeded = BASE_CALM_NEEDED;
    private int sinceRelax = 1000;

    public int evaluate(double p95Millis, double targetMillis) {
        sinceRelax = Math.min(sinceRelax + 1, 1000);
        if (cooldown > 0) {
            cooldown--;
            return level;
        }

        if (p95Millis > targetMillis * SLOW_FACTOR) {
            slowStreak++;
            calmStreak = 0;
        } else if (p95Millis <= targetMillis * CALM_FACTOR) {
            calmStreak++;
            slowStreak = 0;
        } else {
            slowStreak = 0;
            calmStreak = 0;
        }

        if (slowStreak >= SLOW_NEEDED && level < MAX_LEVEL) {
            if (sinceRelax <= 60) {
                calmNeeded = Math.min(calmNeeded * 2, MAX_CALM_NEEDED);
            }
            change(level + 1);
        } else if (calmStreak >= calmNeeded && level > 0) {
            sinceRelax = 0;
            change(level - 1);
        }
        return level;
    }

    private void change(int newLevel) {
        level = newLevel;
        slowStreak = 0;
        calmStreak = 0;
        cooldown = COOLDOWN;
    }

    public void reset() {
        change(0);
        cooldown = 0;
        calmNeeded = BASE_CALM_NEEDED;
        sinceRelax = 1000;
    }

    public int level() {
        return level;
    }

    public double scale() {
        return SCALES[level];
    }

    /** Scales a user limit down. Never raises it, and never goes below {@code floor} because of scaling. */
    public int apply(int userValue, int floor) {
        int scaled = (int) Math.round(userValue * scale());
        return Math.max(scaled, Math.min(floor, userValue));
    }
}
