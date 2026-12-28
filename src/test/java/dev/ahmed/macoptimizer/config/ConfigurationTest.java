package dev.ahmed.macoptimizer.config;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConfigurationTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private Path file() {
        return folder.getRoot().toPath().resolve("macoptimizer.json");
    }

    private ConfigurationManager loaded() {
        ConfigurationManager manager = new ConfigurationManager(file());
        manager.load();
        return manager;
    }

    @Test
    public void settingsSurviveARestart() {
        ConfigurationManager first = loaded();
        first.config().mobDistance = 96;
        first.config().monitor = true;
        first.save();

        MacConfig second = loaded().config();
        assertEquals(96, second.mobDistance);
        assertTrue(second.monitor);
    }

    @Test
    public void missingKeysKeepDefaultsAndBadValuesAreClamped() throws IOException {
        Files.writeString(file(), "{\"mobDistance\": 9999, \"particlesPerTick\": -5, \"itemDistance\": 35}");
        MacConfig config = loaded().config();
        assertEquals(128, config.mobDistance);
        assertEquals(100, config.particlesPerTick);
        assertEquals(32, config.itemDistance);
        assertTrue(config.enabled);
        assertEquals(60, config.targetFps);
    }

    @Test
    public void brokenFileFallsBackToDefaultsAndIsBackedUp() throws IOException {
        Files.writeString(file(), "{ not json");
        assertEquals(64, loaded().config().mobDistance);
        assertTrue(Files.exists(file().resolveSibling("macoptimizer.json.bak")));
    }

    @Test
    public void emptyFileFallsBackToDefaults() throws IOException {
        Files.writeString(file(), "");
        assertEquals(64, loaded().config().mobDistance);
    }

    @Test
    public void resetRestoresDefaultsOnDisk() {
        ConfigurationManager manager = loaded();
        manager.config().enabled = false;
        manager.save();
        manager.resetToDefaults();
        assertTrue(loaded().config().enabled);
    }

    @Test
    public void unchangedConfigIsNotRewritten() throws IOException {
        ConfigurationManager manager = loaded();
        manager.save();
        Files.delete(file());
        manager.save();
        assertFalse(Files.exists(file()));
    }
}
