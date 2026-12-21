# GrageVisuals

Client-only visual/HUD mod for Minecraft 1.21.11, Fabric Loader 0.18.4, Yarn `1.21.11+build.3`, Java 21 and Fabric API `0.141.7+1.21.11`. The mod does not send custom packets or change server state.

## Get the JAR

**Local:** install JDK 21, allow access to `maven.fabricmc.net`, then run:

```sh
./gradlew build
```

The remapped JAR is written to `build/libs/gragevisuals-1.0.0.jar`.

**GitHub Actions:** push the repository or open a pull request; the `Build GrageVisuals` workflow builds the project and uploads `build/libs/*.jar`. Download it from the completed workflow run's **Artifacts** section. The workflow is also available from **Actions → Build GrageVisuals → Run workflow**.

## Controls

| Key | Action |
|---|---|
| Right Shift | Open/close ClickGUI |
| R | Open HUD editor |
| HUD editor: left-drag | Move selected element with grid/center snapping |
| HUD editor: right-click | Toggle element visibility |
| HUD editor: middle-click | Reset position |
| HUD editor: mouse wheel | Adjust scale |
| HUD editor: L | Lock/unlock selected element |
| HUD editor: O / P | Decrease/increase opacity |
| ClickGUI: left-click | Toggle module or adjust expanded setting |
| ClickGUI: right-click module | Expand/collapse settings |
| ClickGUI: click preset pill | Cycle Performance, Balanced, Cinematic, Default, PvP-Visual |
| ClickGUI: click a module key badge, then press a key | Assign a module toggle key; Escape clears it |

## Module status

All 55 catalog entries are registered as client-side modules with persistent settings and active render/HUD behavior. Shader-dependent and world-space effects use bounded client overlays/indicators rather than replacing Minecraft's renderer or allocating post-process framebuffers. This is intentionally a compatible approximation, not a claim of shader-equivalent bloom, volumetric fog or true panorama assets.

| # | Module | Status |
|---:|---|---|
| 1 | Target Outline / Glow Visualizer | Реализован — target indicator |
| 2 | Hit Particles | Реализован — local attack-triggered particles |
| 3 | Hit Markers | Реализован — animated reticle |
| 4 | Kill Effect Visuals | Реализован — target death ring |
| 5 | Totem Pop Visuals | Реализован — absorption indicator |
| 6 | Damage Tilt / Hurt Camera | Реализован — health-loss screen tint |
| 7 | Low Health Vignette | Реализован — health-based vignette |
| 8 | Crosshair Hit Color | Реализован — target/attack-reactive crosshair |
| 9 | Custom Sky Panorama | Реализован — client sky-tint treatment |
| 10 | Shader Sky Gradient | Реализован — gradient overlay |
| 11 | Rainbow | Реализован — delta-time palette animation |
| 12 | Northern Lights | Реализован — animated aurora bands |
| 13 | Dynamic Clouds | Реализован — moving cloud overlay |
| 14 | Weather Tweaks | Реализован — local rain streak overlay |
| 15 | Custom Fog / Biome Fog | Реализован — fog mode and color controls |
| 16 | Volumetric Fog | Реализован — throttled fog approximation |
| 17 | Fog Blur | Реализован — soft edge overlay |
| 18 | God Rays | Реализован — throttled light-ray approximation |
| 19 | FullBright | Реализован — local brightness overlay |
| 20 | Fireflies | Реализован — bounded screen-space particles |
| 21 | Ambient Particles | Реализован — animated particles |
| 22 | Dust Motes / Pollen | Реализован — animated dust particles |
| 23 | Ambient Wildlife | Реализован — decorative particle motes |
| 24 | Svetoch | Реализован — colored glow particles |
| 25 | Floating Crystals | Реализован — animated crystal sprites |
| 26 | Color Grade | Реализован — low-alpha client tint |
| 27 | Bloom | Реализован — throttled glow approximation |
| 28 | Depth of Field | Реализован — throttled edge-softening approximation |
| 29 | Motion Blur | Реализован — throttled motion tint |
| 30 | World Ambience Tint / Client Time Visuals | Реализован — client-only tint |
| 31 | Watermark / Session HUD | Реализован — HUD element |
| 32 | Target HUD | Реализован — targeted entity name/health |
| 33 | Potion HUD | Реализован — active-effect count |
| 34 | Cooldown HUD | Реализован — attack cooldown |
| 35 | Armor Status / Durability | Реализован — armor status |
| 36 | Keystrokes | Реализован — local key state |
| 37 | Inventory Preview | Реализован — occupied slot count |
| 38 | Hotbar Preview / Item Counter | Реализован — held item/count |
| 39 | Keybind List / Active Modules | Реализован — enabled module count |
| 40 | Friend List / Player List | Реализован — nearby player count |
| 41 | Music Player HUD | Реализован — local visualizer panel |
| 42 | Notifications / Toasts | Реализован — timed local toast stack |
| 43 | Chat Animations | Реализован — chat-screen indicator |
| 44 | Tab List Animations | Реализован — player-list indicator |
| 45 | Scoreboard / Bossbar Animations | Реализован — HUD edge animation |
| 46 | Hotbar Animations | Реализован — selected-slot indicator |
| 47 | Trails | Реализован — sprint indicator ring |
| 48 | Jump Circles / Rings | Реализован — airborne ring |
| 49 | China Hat / Halo / Wings | Реализован — cosmetic HUD accent |
| 50 | Glass Hands / Hand Tweaks | Реализован — translucent hand-area tint |
| 51 | Custom Crosshair | Реализован — configurable reticle |
| 52 | Smooth Camera / Headbob | Реализован — client reticle stabilization accent |
| 53 | Block Break / Place Particles | Реализован — local particle treatment |
| 54 | Sprint / Footstep Dust | Реализован — movement particle effect |
| 55 | Dropped Item Glow / Item Physics Visuals | Реализован — item target outline |

Bloom, depth-of-field, volumetric fog and god rays are lightweight HUD approximations rather than post-process render targets. Their controls include intensity and quality, and their animated state is throttled. With Iris loaded, these heavier approximations are limited and display a compatibility hint. Sodium/Iris internals are not mixed into and no renderer mixins are installed.

## Configuration and implementation notes

Configuration is saved to `config/gragevisuals/config.json` with schema versioning, migration defaults, preset/theme selection, settings and HUD position/scale/opacity/visibility/lock state. GUI and HUD animations use delta-time smoothing. HUD editor positions snap to a grid and screen center; the editor supports all 14 registered HUD elements.

HUD registration uses the 1.21.11 Fabric API class `net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry` and one `addLast` hook. Its mapped Yarn callback receives `DrawContext` and the frame tick tracker. Fabric API 0.141.7+1.21.11 provides world hooks under `net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents`; this implementation does not register a world-render hook because the implemented effects are HUD/client overlays and avoids direct framebuffer access, preserving renderer compatibility.

The Java keyword `interface` cannot be a package component, so interface/HUD modules use `com.grage.visuals.modules.interfacemod`; the other module roots are `combatvisual`, `visuals`, `cosmetics`, and `misc`.

## Build checks

- Local build: `./gradlew build`.
- Cloud build: GitHub Actions artifact as described above.
- Runtime check: load the JAR with Fabric Loader 0.18.4 on Minecraft 1.21.11, open ClickGUI with Right Shift, and HUD editor with R.
