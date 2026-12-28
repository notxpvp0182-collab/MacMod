package dev.ahmed.macoptimizer.sodium;

import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BiConsumer;
import java.util.function.Function;

/** Adds the MacOptimizer pages to Sodium's Video Settings through Sodium's public config API. */
public final class SodiumIntegration implements ConfigEntryPoint {
    private final StorageEventHandler storage = () -> OptimizationManager.configurationManager().save();
    private final MacConfig defaults = new MacConfig();
    private ConfigBuilder builder;

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        this.builder = builder;
        builder.registerOwnModOptions()
                .setName("MacOptimizer")
                .addPage(generalPage())
                .addPage(entityPage())
                .addPage(effectsPage());
    }

    private OptionPageBuilder generalPage() {
        OptionGroupBuilder main = builder.createOptionGroup()
                .setName(Component.literal("General"));
        toggle(main, "enabled", "MacOptimizer", "Master switch for every MacOptimizer limit.",
                c -> c.enabled, (c, v) -> c.enabled = v);
        toggle(main, "adaptive", "Automatic optimization",
                "Tightens the limits while frame times are above target, then restores them.",
                c -> c.adaptive, (c, v) -> c.adaptive = v);
        slider(main, "target_fps", "Target FPS", "The frame rate automatic optimization tries to hold.",
                30, 120, 5, " FPS", c -> c.targetFps, (c, v) -> c.targetFps = v);
        toggle(main, "monitor", "Performance monitor", "Shows frame times, memory and counts on screen.",
                c -> c.monitor, (c, v) -> c.monitor = v);

        OptionGroupBuilder reset = builder.createOptionGroup();
        reset.addOption(builder.createExternalButtonOption(id("reset"))
                .setName(Component.literal("Reset to defaults"))
                .setTooltip(Component.literal("Restores every MacOptimizer setting. Other mods are not touched."))
                .setScreenConsumer(current -> {
                    Minecraft client = Minecraft.getInstance();
                    client.setScreen(new ConfirmScreen(confirmed -> {
                        if (confirmed) {
                            OptimizationManager.configurationManager().resetToDefaults();
                        }
                        // Close after a reset so the menu cannot show stale values.
                        client.setScreen(confirmed ? null : current);
                    }, Component.literal("Reset MacOptimizer?"),
                            Component.literal("All MacOptimizer settings return to their defaults.")));
                }));

        return builder.createOptionPage()
                .setName(Component.literal("General"))
                .addOptionGroup(main)
                .addOptionGroup(reset);
    }

    private OptionPageBuilder entityPage() {
        OptionGroupBuilder entities = builder.createOptionGroup()
                .setName(Component.literal("Entity distance"));
        toggle(entities, "entity_culling", "Limit entity distance",
                "Stops drawing far-away mobs, items and armor stands. Players are always drawn.",
                c -> c.entityDistanceCulling, (c, v) -> c.entityDistanceCulling = v);
        slider(entities, "mob_distance", "Mobs", "Also applies to mob-based NPCs.",
                32, 128, 8, " blocks", c -> c.mobDistance, (c, v) -> c.mobDistance = v);
        slider(entities, "item_distance", "Items and XP orbs", "Dropped items and experience orbs.",
                16, 96, 8, " blocks", c -> c.itemDistance, (c, v) -> c.itemDistance = v);
        slider(entities, "armor_stand_distance", "Armor stands", "Stands with a visible name are never limited.",
                16, 96, 8, " blocks", c -> c.armorStandDistance, (c, v) -> c.armorStandDistance = v);

        OptionGroupBuilder extras = builder.createOptionGroup()
                .setName(Component.literal("Name tags and hitboxes"));
        toggle(extras, "name_tags", "Limit mob name tags", "Player and armor stand names are unaffected.",
                c -> c.nameTagCulling, (c, v) -> c.nameTagCulling = v);
        slider(extras, "name_tag_distance", "Name tag distance", "Vanilla's maximum is 64 blocks.",
                16, 64, 8, " blocks", c -> c.nameTagDistance, (c, v) -> c.nameTagDistance = v);
        toggle(extras, "hitboxes", "Limit F3+B hitboxes", "Draws hitboxes only for nearby entities.",
                c -> c.hitboxCulling, (c, v) -> c.hitboxCulling = v);
        slider(extras, "hitbox_distance", "Hitbox distance", "How far hitboxes are drawn.",
                8, 128, 8, " blocks", c -> c.hitboxDistance, (c, v) -> c.hitboxDistance = v);

        return builder.createOptionPage()
                .setName(Component.literal("Entities"))
                .addOptionGroup(entities)
                .addOptionGroup(extras);
    }

    private OptionPageBuilder effectsPage() {
        OptionGroupBuilder particles = builder.createOptionGroup()
                .setName(Component.literal("Particles"));
        toggle(particles, "particle_limit", "Limit particle bursts",
                "Caps new particles per tick to soften explosions and fireworks.",
                c -> c.particleLimit, (c, v) -> c.particleLimit = v);
        slider(particles, "particles_per_tick", "Particles per tick", "Lower is smoother but sparser.",
                100, 2000, 100, "", c -> c.particlesPerTick, (c, v) -> c.particlesPerTick = v);
        toggle(particles, "break_limit", "Limit break effects",
                "Caps how many blocks spawn breaking debris in one tick. Drops are unaffected.",
                c -> c.blockBreakLimit, (c, v) -> c.blockBreakLimit = v);
        slider(particles, "breaks_per_tick", "Break effects per tick", "Blocks per tick that show debris.",
                1, 64, 1, "", c -> c.blockBreaksPerTick, (c, v) -> c.blockBreaksPerTick = v);

        OptionGroupBuilder blocks = builder.createOptionGroup()
                .setName(Component.literal("Blocks and sound"));
        toggle(blocks, "block_entities", "Limit block entity distance",
                "Far chests, signs and similar are not animated or drawn. Beacons and end gateways are exempt.",
                c -> c.blockEntityCulling, (c, v) -> c.blockEntityCulling = v);
        slider(blocks, "block_entity_distance", "Block entity distance", "How far block entities are drawn.",
                16, 64, 8, " blocks", c -> c.blockEntityDistance, (c, v) -> c.blockEntityDistance = v);
        toggle(blocks, "sound_throttle", "Merge repeated sounds",
                "Skips extra copies of one sound at one block within 50 ms. Music is unaffected.",
                c -> c.soundThrottle, (c, v) -> c.soundThrottle = v);
        slider(blocks, "identical_sounds", "Copies allowed", "Identical sounds allowed per 50 ms.",
                1, 16, 1, "", c -> c.identicalSounds, (c, v) -> c.identicalSounds = v);

        return builder.createOptionPage()
                .setName(Component.literal("Effects and blocks"))
                .addOptionGroup(particles)
                .addOptionGroup(blocks);
    }

    private void toggle(OptionGroupBuilder group, String path, String name, String tooltip,
                        Function<MacConfig, Boolean> get, BiConsumer<MacConfig, Boolean> set) {
        group.addOption(builder.createBooleanOption(id(path))
                .setName(Component.literal(name))
                .setTooltip(Component.literal(tooltip))
                .setStorageHandler(storage)
                .setBinding(v -> set.accept(OptimizationManager.config(), v),
                        () -> get.apply(OptimizationManager.config()))
                .setDefaultValue(get.apply(defaults)));
    }

    private void slider(OptionGroupBuilder group, String path, String name, String tooltip,
                        int min, int max, int step, String unit,
                        Function<MacConfig, Integer> get, BiConsumer<MacConfig, Integer> set) {
        group.addOption(builder.createIntegerOption(id(path))
                .setName(Component.literal(name))
                .setTooltip(Component.literal(tooltip))
                .setStorageHandler(storage)
                .setBinding(v -> set.accept(OptimizationManager.config(), v),
                        () -> get.apply(OptimizationManager.config()))
                .setDefaultValue(get.apply(defaults))
                .setRange(min, max, step)
                .setValueFormatter(v -> Component.literal(v + unit)));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("macoptimizer", path);
    }
}
