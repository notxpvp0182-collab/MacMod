# MacOptimizer 1.0.0

Fabric client mod for Minecraft 1.21.11 that reduces frame-time spikes, used alongside Sodium.

**Status: not yet compiled or run.** The plain-Java logic (frame statistics, automatic
optimization, budgets, config) passes its unit tests. The parts that touch Minecraft have
not been built. No performance gain has been measured.

## Build

1. Create a GitHub repository and upload the contents of this folder, including `.github`.
2. Open the **Actions** tab and wait for **Build**.
3. Download the `MacOptimizer-jar` artifact and unzip it.
4. Put the `.jar` (not the `-sources` one) in `mods` with Fabric API and Sodium 0.8+.

With Java 21 and Gradle 9.4.1 installed, `gradle build` does the same locally.

## Settings

Options > Video Settings > MacOptimizer (General, Entities, Effects and blocks).
Saved to `config/macoptimizer.json`.

## What it does

| Feature | Effect | Default |
|---|---|---|
| Entity distance | Skips drawing far mobs / items / armor stands | 64 / 32 / 48 blocks |
| Mob name tags | Skips far name tags | 40 blocks |
| F3+B hitboxes | Draws nearby ones only | 32 blocks |
| Block entities | Skips far chests, signs, etc. | 48 blocks |
| Particle bursts | Caps new particles per tick | 500 |
| Break effects | Caps debris effects per tick | 8 blocks |
| Repeated sounds | Caps identical sounds per 50 ms | 4 |
| Automatic optimization | Lowers the distance, particle and break limits by up to 45% when frames are slow | on, 60 FPS |
| Monitor | FPS, 1% low, frame time, memory, counts | off |

These are visible trade-offs: at default settings, distant things are not drawn.

## Deliberately not included

| Requested | Why |
|---|---|
| Frustum and occlusion culling | Vanilla and Sodium already do it |
| Chunk building and scheduling | Sodium replaces this system |
| Animating only visible textures | Sodium has it |
| Texture atlas, upload and caching | No safe gain identified without profiling |
| Animation LOD, render-state caching | High risk of glitches without profiling |
| Memory "cleaning", extra threads | Usually adds stutter on two cores |
| Block update processing | Changing it risks gameplay correctness |

Camera-turn stutter has no dedicated feature; it is mostly chunk and frustum work that Sodium owns.

## Test checklist

- [ ] Game starts with Fabric API and Sodium
- [ ] MacOptimizer appears in Video Settings; Apply, restart, values persist
- [ ] Also with Sodium Extra, More Culling, and Reese's Sodium Options
- [ ] Mobs, items and chests disappear and reappear at the set distances
- [ ] F3+B works
- [ ] TNT and firework displays: no crash, fewer particles
- [ ] Join a multiplayer server
- [ ] Compare the monitor's 1% low in the same spot with the master switch on and off
      (turn automatic optimization off first so both runs are repeatable)
