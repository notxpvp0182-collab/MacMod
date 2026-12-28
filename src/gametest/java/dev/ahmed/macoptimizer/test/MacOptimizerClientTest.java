package dev.ahmed.macoptimizer.test;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.Window;
import dev.ahmed.macoptimizer.OptimizationManager;
import dev.ahmed.macoptimizer.config.MacConfig;
import dev.ahmed.macoptimizer.feature.BlockOptimization;
import dev.ahmed.macoptimizer.feature.EntityOptimization;
import dev.ahmed.macoptimizer.feature.ParticleOptimization;
import dev.ahmed.macoptimizer.feature.SoundOptimization;
import dev.ahmed.macoptimizer.sodium.SodiumIntegration;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * Starts the real game with Sodium and the other supported mods, then checks that each
 * limit actually takes effect. It does not measure performance.
 */
public class MacOptimizerClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // A jar built for another loader is only skipped with a warning, so ask for each mod.
        for (String mod : List.of("sodium", "sodium-extra", "reeses-sodium-options", "cloth-config", "moreculling")) {
            check(FabricLoader.getInstance().isModLoaded(mod), mod + " is not loaded");
        }

        // Loading every mixin target fails the run if any injection does not apply.
        List<Class<?>> targets = List.of(Window.class, FramerateLimitTracker.class, Minecraft.class,
                EntityRenderer.class, EntityHitboxDebugRenderer.class, BlockEntityRenderDispatcher.class,
                ParticleEngine.class, FireworkParticles.Starter.class, ClientLevel.class, SoundEngine.class);
        check(targets.size() == 10, "mixin targets");
        check(SodiumIntegration.registered(), "Sodium did not load the MacOptimizer settings pages");

        context.runOnClient(client -> {
            MacConfig config = OptimizationManager.config();
            config.adaptive = false;
            config.backgroundFpsLimit = false;
            config.monitor = true;
        });

        context.setScreen(() -> new OptionsScreen(new TitleScreen(), Minecraft.getInstance().options));
        context.clickScreenButton("options.video");
        context.waitTicks(10);
        context.takeScreenshot("video-settings");
        context.setScreen(TitleScreen::new);

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            TestServerContext server = world.getServer();
            server.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 10");
            server.runCommand("kill @e[type=!player]");
            context.waitTicks(40);

            crowdLimit(context, server);
            distanceLimit(context, server);
            blockEntityLimit(context, server);
            particleAndBreakLimits(context);
            soundLimit(context);
            fireworks(context, server);
            context.takeScreenshot("in-world");
        }
    }

    private void crowdLimit(ClientGameTestContext context, TestServerContext server) {
        for (int i = 0; i < 8; i++) {
            server.runCommand("execute at @a run summon cow ~ ~ ~5 {NoAI:1b}");
        }
        context.waitTicks(20);
        int skipped = context.computeOnClient(client -> EntityOptimization.skippedLastFrame());
        check(skipped == 0, "8 cows are within the limit, but " + skipped + " were skipped");

        for (int i = 0; i < 12; i++) {
            server.runCommand("execute at @a run summon cow ~ ~ ~5 {NoAI:1b}");
        }
        context.waitTicks(20);
        skipped = context.computeOnClient(client -> EntityOptimization.skippedLastFrame());
        check(skipped == 12, "expected 12 of 20 stacked cows to be skipped, got " + skipped);
        server.runCommand("kill @e[type=cow]");
        context.waitTicks(40);
    }

    private void distanceLimit(ClientGameTestContext context, TestServerContext server) {
        context.runOnClient(client -> OptimizationManager.config().mobDistance = 32);
        server.runCommand("execute at @a run summon cow ~ ~ ~40 {NoAI:1b}");
        context.waitTicks(20);
        int skipped = context.computeOnClient(client -> EntityOptimization.skippedLastFrame());
        check(skipped == 1, "expected the distant cow to be skipped, got " + skipped);
        server.runCommand("kill @e[type=cow]");
        context.waitTicks(40);
    }

    private void blockEntityLimit(ClientGameTestContext context, TestServerContext server) {
        context.runOnClient(client -> OptimizationManager.config().blockEntityDistance = 16);
        server.runCommand("execute at @a run setblock ~ ~ ~30 chest");
        context.waitTicks(40);
        int skipped = context.computeOnClient(client -> BlockOptimization.skippedLastFrame());
        check(skipped >= 1, "expected the distant chest to be skipped");
    }

    private void particleAndBreakLimits(ClientGameTestContext context) {
        context.waitTicks(5);
        long particles = context.computeOnClient(client -> {
            OptimizationManager.config().particlesPerTick = 100;
            ParticleOptimization.BUDGET.drainRejected();
            for (int i = 0; i < 500; i++) {
                client.level.addParticle(ParticleTypes.FLAME, client.player.getX(), client.player.getY() + 1,
                        client.player.getZ() + 3, 0, 0, 0);
            }
            return ParticleOptimization.BUDGET.drainRejected();
        });
        check(particles >= 400, "particle limit refused only " + particles);

        long breaks = context.computeOnClient(client -> {
            BlockOptimization.BREAK_BUDGET.drainRejected();
            BlockPos pos = client.player.blockPosition().offset(0, 0, 4);
            for (int i = 0; i < 20; i++) {
                client.level.addDestroyBlockEffect(pos, Blocks.STONE.defaultBlockState());
            }
            return BlockOptimization.BREAK_BUDGET.drainRejected();
        });
        check(breaks >= 12, "break effect limit refused only " + breaks);
    }

    private void soundLimit(ClientGameTestContext context) {
        long sounds = context.computeOnClient(client -> {
            SoundOptimization.THROTTLE.drainRejected();
            for (int i = 0; i < 20; i++) {
                client.getSoundManager().play(new SimpleSoundInstance(SoundEvents.STONE_BREAK, SoundSource.BLOCKS,
                        1.0F, 1.0F, RandomSource.create(), client.player.blockPosition()));
            }
            return SoundOptimization.THROTTLE.drainRejected();
        });
        check(sounds >= 12, "sound limit refused only " + sounds);
    }

    private void fireworks(ClientGameTestContext context, TestServerContext server) {
        // The monitor reads and clears the same counter, so it must be off while waiting.
        context.runOnClient(client -> {
            OptimizationManager.config().monitor = false;
            ParticleOptimization.BUDGET.drainRejected();
        });
        server.runCommand("execute at @a run summon firework_rocket ~ ~3 ~10 {LifeTime:5,FireworksItem:"
                + "{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":"
                + "{explosions:[{shape:\"large_ball\",colors:[16711680],has_trail:true}]}}}}");
        context.waitTicks(60);
        long refused = context.computeOnClient(client -> ParticleOptimization.BUDGET.drainRejected());
        check(refused > 0, "the firework never reached the particle limit");
        context.runOnClient(client -> OptimizationManager.config().monitor = true);
        context.waitTicks(20);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
