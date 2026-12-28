package dev.ahmed.macoptimizer.feature;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Optional hotkeys, unbound until the player assigns them in Controls. */
public final class KeyControls {
    private KeyControls() {
    }

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("macoptimizer", "keys"));
        KeyMapping toggle = key("key.macoptimizer.toggle", category);
        KeyMapping monitor = key("key.macoptimizer.monitor", category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                MacConfig config = OptimizationManager.config();
                config.enabled = !config.enabled;
                OptimizationManager.configurationManager().save();
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("MacOptimizer " + (config.enabled ? "on" : "off")), true);
                }
            }
            while (monitor.consumeClick()) {
                MacConfig config = OptimizationManager.config();
                config.monitor = !config.monitor;
                OptimizationManager.configurationManager().save();
            }
        });
    }

    private static KeyMapping key(String name, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
    }
}
