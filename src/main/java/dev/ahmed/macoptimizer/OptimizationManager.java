package dev.ahmed.macoptimizer;

import dev.ahmed.macoptimizer.config.ConfigurationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.core.AdaptiveController;
import net.fabricmc.loader.api.FabricLoader;

/** Shared state for all optimization modules. */
public final class OptimizationManager {
    private static final ConfigurationManager CONFIG = createConfig();
    private static final AdaptiveController ADAPTIVE = new AdaptiveController();

    private OptimizationManager() {
    }

    private static ConfigurationManager createConfig() {
        ConfigurationManager manager = new ConfigurationManager(
                FabricLoader.getInstance().getConfigDir().resolve("macoptimizer.json"));
        manager.load();
        return manager;
    }

    public static MacConfig config() {
        return CONFIG.config();
    }

    public static ConfigurationManager configurationManager() {
        return CONFIG;
    }

    public static AdaptiveController adaptive() {
        return ADAPTIVE;
    }

    /** The user's limit, lowered by the adaptive level when automatic optimization is on. */
    public static int effective(int userValue, int floor) {
        return config().adaptive ? ADAPTIVE.apply(userValue, floor) : userValue;
    }
}
