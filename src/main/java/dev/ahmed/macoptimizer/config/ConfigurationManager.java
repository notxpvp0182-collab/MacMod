package dev.ahmed.macoptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigurationManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private MacConfig config = new MacConfig();
    private String lastWritten;

    public ConfigurationManager(Path file) {
        this.file = file;
    }

    public MacConfig config() {
        return config;
    }

    /** Never throws: a missing or broken file yields defaults. A broken file is kept as {@code .bak}. */
    public void load() {
        config = new MacConfig();
        if (!Files.exists(file)) {
            return;
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            MacConfig loaded = GSON.fromJson(text, MacConfig.class);
            if (loaded != null) {
                config = loaded.sanitize();
                lastWritten = text;
            }
        } catch (IOException | JsonParseException e) {
            System.err.println("[MacOptimizer] Could not read " + file + ", using defaults: " + e.getMessage());
            try {
                Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // The backup is a convenience; defaults still apply.
            }
        }
    }

    /** Writes only when something changed, through a temporary file so a crash cannot truncate the config. */
    public void save() {
        String text = GSON.toJson(config.sanitize());
        if (text.equals(lastWritten)) {
            return;
        }
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, text, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            lastWritten = text;
        } catch (IOException e) {
            System.err.println("[MacOptimizer] Could not save " + file + ": " + e.getMessage());
        }
    }

    public void resetToDefaults() {
        config = new MacConfig();
        save();
    }
}
