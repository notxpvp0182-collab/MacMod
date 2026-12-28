# MacOptimizer 1.0.0

Fabric client mod for Minecraft 1.21.11 that reduces frame-time spikes, used alongside Sodium.

**Status:** every release has been launched on Linux with Sodium, Sodium Extra, More Culling and
Reese's Sodium Options, and its limits checked in a real world. Not yet tested on macOS, and no
speed-up has been measured.

## Download

Take the `.jar` from the latest [release](../../releases/latest) and put it in `mods` with
Fabric API and Sodium 0.8+.

## Build and release

Every push compiles the mod, runs the unit tests and launches the game. On `main`, a release
is then created for the `mod_version` in `gradle.properties` if it does not exist yet, so raise
that number (and edit `RELEASE_NOTES.md`) to publish a new one.

## Settings

Options > Video Settings > MacOptimizer (General, Entities, Effects and blocks, Presets and tools).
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
| Monitor | FPS, 1% low, frame time graph, memory, counts | off |
| Item frames and paintings | Skips far ones | 48 blocks |
| Piled-up mobs and items | Draws only a few per block | 8 each |
| Background FPS | Lower frame rate when another window is in front | 15 FPS |
| Half resolution (macOS) | Renders a quarter of the pixels, less sharp; restart | off |
| Presets | Balanced, Performance, Max FPS | Balanced |
| A/B benchmark | Measures the limits on, then off, and reports in chat | - |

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
