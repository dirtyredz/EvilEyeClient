# STRUCTURE - Evil Eye Client

<!-- Last full review: never -->

Code map. Behaviour: [FEATURES.md](FEATURES.md). Design: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Layout

- `src/main/java/io/github/dirtyredz/evileyeclient/` — mod entry (`EvilEyeClient`) and client registration (`ClientBootstrap`); no feature logic
- `src/main/java/io/github/dirtyredz/evileyeclient/config/` — the client config spec, one section class per feature, colour parsing
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/` — experimental-warning settings
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/mixin/` — create-world and open-world prompt seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/pickup/` — pick-up log model, layout, sources, text and HUD layer
- `src/main/java/io/github/dirtyredz/evileyeclient/pickup/render/` — entry sprites and the fade buffer
- `src/main/java/io/github/dirtyredz/evileyeclient/pickup/mixin/` — take-packet seam; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/effects/` — effect widget settings, grid layout, arrangement cache, renderer, HUD and screen handlers
- `src/main/java/io/github/dirtyredz/evileyeclient/effects/mixin/` — menu-type accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/health/` — heart palettes, layout and the health layer
- `src/main/java/io/github/dirtyredz/evileyeclient/health/atlas/` — GUI atlas source deriving tinted hearts; pixel tint math
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/` — description keys, lookup cache, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/mixin/` — tooltip seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/food/` — food math, held-food query, HUD layers, tooltips, F3 line, server snapshot state
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/` — loader-gated adapters: `tweaks/` (inter-mod sinks), `jei/`, `emi/` (exclusion areas), `thirst/` (Thirst Was Taken overlays)
- `src/main/resources/` — `META-INF/neoforge.mods.toml`, one mixin config per feature, lang, generated textures, `assets/minecraft/atlases/gui.json`, `assets/appleskin/` (re-skinnable default food sheet)
- `src/test/java/io/github/dirtyredz/evileyeclient/` — pure JUnit tests mirroring the feature packages
- `src/gameTest/java/io/github/dirtyredz/evileyeclient/` — dedicated-server GameTests (`GameTestFixtures` at the root, one class per feature); never in the release jar
- `src/gameTest/resources/` — the `empty` GameTest structure
- `tools/textures/` — the texture generator (run by hand; output is committed)
- `docs/` — architecture, decisions, gotchas, upstream contracts, release notes
- `.github/`, `.ci/`, `gradle/`, `gradlew*`, `.gitattributes`, `.gitignore`, `tools/test-world/datapack/` — synced workspace tooling; edit `tools/mod-template/` in the workspace and sync

## Components

| Component | Files | Responsibility |
|---|---|---|
| Bootstrap | `EvilEyeClient`, `ClientBootstrap` | Client-only registration of config, listeners and layers |
| Config | `config/ClientConfig`, `*Section`, `SmallSections`, `ConfigColors` | Spec, reload, immutable snapshots, generation counter |
| Warnings | `warnings/mixin/*` | Skip experimental prompts without touching world data |
| Pick-up log | `pickup/PickupLog`, `PickupEntry`, `PickupMergeKeys`, `PickupLayout` (pure) | Bounded indexed aggregation and geometry |
| Pick-up I/O | `pickup/PickupSources`, `pickup/mixin/*`, `PickupHud`, `PickupText`, `render/*` | Take packet and receipts in, cached text and faded sprites out |
| Effects | `effects/EffectGridLayout`, `EffectWidgetMath` (pure), `EffectArrangement` | Grid, durations, blink, blacklist; rebuild-on-change cache |
| Effects UI | `effects/HudEffects`, `ScreenEffects`, `EffectWidgetRenderer` | Replace vanilla HUD and inventory effect drawing, tooltips, viewer areas |
| Hearts | `health/HeartLayout` (pure), `HeartSprites`, `HealthHud` | Row/colour stacking, palette sprites, the health layer |
| Heart atlas | `health/atlas/TintedHeartSource`, `HeartTint` (pure) | Tinted variants of the active pack's hearts at resource load |
| Enchantments | `tooltips/enchantments/DescriptionKeys` (pure), `EnchantmentDescriptions`, mixins | Key convention, cached lookup, tooltip insertion |
| Food | `food/FoodMath`, `FlashAlpha` (pure), `HeldFood`, `FoodSnapshotState`, `FoodHud`, `FoodTooltips`, `FoodDebugText` | Estimates, previews, overlays, tooltips, F3 |
| Integrations | `integration/tweaks/TweaksBridge`, `jei/*`, `emi/*`, `thirst/*` | Optional mods, each loaded only when present |

## Dependency direction

`mixin` -> feature handlers -> pure layout/math classes -> settings records. Feature packages read
`config/ClientConfig` snapshots. `food/FoodHud` uses `health/HealthHud` for the coloured health
preview (one direction only). `integration/*` depends on features, never the reverse; `TweaksBridge`
hands `PickupSources` and `FoodSnapshotState` methods to Evil Eye Tweaks as sinks.
