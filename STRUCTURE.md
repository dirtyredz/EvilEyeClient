# STRUCTURE - Evil Eye Client

## Client 0.10 presentation

- `inventory/equipment/EquipmentPainter.slot` is the shared background path for fixed and curio slots;
  it samples the active vanilla inventory texture, without bundling a slot asset.
- `inventory/equipment/slotgrid/SlotGroup` (pure cell parity, outline rects, curio split), `SlotGroupArt` + `Blit` + `PixelMask`
  (pure texture-source decisions) and `SlotGroupPainter` (issues the blits) draw every slot group; `EquipmentGridLayout.fixedGroups/curioGroups` choose the groups.
- `inventory/equipment/EquipmentTab`, `EquipmentGridLayout`, `EquipmentInfoLayout`, `EquipmentInfoFormat`
  own pure tab bounds, growing slot grids, information columns/pages/hit testing and formatting.
  `EquipmentTabButton` draws attached tabs in the panel's style. `EquipmentInfoPanel` reads attributes and
  live effects and draws their MobEffect atlas sprites. `EquipmentScreen` keeps the existing menu, IMC,
  visibility and viewer seams, hiding every menu slot on the information tab.
- `screens/settings/widgets/ProviderSidebar`, `CycleControl`, `ResetControl`, `LogoButton` own navigation and
  compact controls; `layout/SidebarLayout` owns sidebar hit boxes. Search remains in `model/SettingsSearch`.
- `config/StringChoice` stores enum names as validated strings and supplies choice metadata to `SpecCatalog`.
  `tools/textures/GenerateTextures.java` generates the shared pause/mod-list eye logo.
  The pause-only `LogoButton` extends vanilla `Button` so its frame follows the active resource pack.

<!-- Last full review: never -->

Code map. Behaviour: [FEATURES.md](FEATURES.md). Design: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Layout

- `src/main/java/io/github/dirtyredz/evileyeclient/placement/` — pure settings, target geometry and sequence policy; common read-only PlacementRay; client reach-around, placement/breaking controllers and input lifetime
- `src/main/java/io/github/dirtyredz/evileyeclient/placement/mixin/` — two client-only repeat-delay accessors
- `src/main/java/io/github/dirtyredz/evileyeclient/config/PlacementSection.java` — four described placement settings; matching pure and GameTests under the test source sets' `placement/`

- `src/main/java/io/github/dirtyredz/evileyeclient/` — mod entry (`EvilEyeClient`) and client registration (`ClientBootstrap`); no feature logic
- `src/main/java/io/github/dirtyredz/evileyeclient/config/` — the client config spec, one section class per feature, colour parsing
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/` — experimental-warning settings
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/mixin/` — create-world and open-world prompt seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/` — grouping parent for the in-game status displays below; no code of its own
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/` — pick-up log model, layout, sources, text and HUD layer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/render/` — entry sprites and the fade buffer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/mixin/` — take-packet seam; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/effects/` — effect widget settings, grid layout, arrangement cache, renderer, HUD and screen handlers
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/effects/mixin/` — menu-type accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/health/` — heart palettes, layout and the health layer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/health/atlas/` — GUI atlas source deriving tinted hearts; pixel tint math
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/magnet/` — Electromagnet charge widget: pick and layout (pure), scanner, HUD layer, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/food/` — food math, held-food query, HUD layers, tooltips, F3 line, server snapshot state
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/` — description keys, lookup cache, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/mixin/` — tooltip seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/advancements/` — full-size advancements screen, tabs, widgets, tooltip, painters, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/advancements/layout/` — pure window, tab, criteria, line and scroll math
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/controls/` — searchable Key Binds screen, binding index, query and filter (pure), free-keys list
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/controls/mixin/` — Key Binds screen and entry accessors; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/` — equipment panel: screen over Tweaks' menu, view, pure layout/viewport/interaction policy, painter, scroll controls, Visibility editor, menu description, EMI transfer layout
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/mixin/` — slot position accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/cosmeticarmor/` — cosmetic armour display: per-player state, render policy (pure), render scope, glue, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/cosmeticarmor/mixin/` — player renderer wraps; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/gestures/` — mouse drag and wheel gestures: pure policy, drag and wheel planning, the screen adapter
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/gestures/mixin/` — container-screen accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/recipebook/` — recipe-book button hiding and its setting
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/recipebook/mixin/` — image-button accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/sidebar/` — inventory sidebar buttons: button commands and grid placement (pure), settings, widget, screen adapter
- `src/main/java/io/github/dirtyredz/evileyeclient/options/defaults/` — first-install key, options and server-list defaults (pure key rules plus the applier)
- `src/main/java/io/github/dirtyredz/evileyeclient/options/defaults/mixin/` — options-load and key-mapping seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/options/resourcepacks/` — resource-pack policy (pure parser) and its application
- `src/main/java/io/github/dirtyredz/evileyeclient/options/resourcepacks/mixin/` — pack, repository, options and reload-failure seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/` — loader-gated adapters: `tweaks/` (inter-mod hand-off: pick-up, food, equipment, cosmetic armour), `jei/`, `emi/` (exclusion areas, equipment recipe fill; `emi/mixin/` JEI-bridge slot lookup), `enderio/` (Ender IO screen z-leak guard), `professions/` (JEI villager category), `thirst/` (Thirst Was Taken overlays), `curios/` (Curios slot stacks for the magnet widget; equipment-panel entry routing, below)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/curios/` — entry routing from Curios's key and inventory button to the equipment panel; names no Curios type
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/curios/mixin/` — `@Pseudo` wraps on Curios's key handler and inventory button; nothing else may live here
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
| Bootstrap | `EvilEyeClient`, `ClientBootstrap` | Client-only registration of config, listeners, layers and keys |
| Config | `config/ClientConfig`, `*Section`, `SmallSections`, `ConfigColors` | Spec, reload, immutable snapshots, generation counter |
| Warnings | `warnings/mixin/*` | Skip experimental prompts without touching world data |
| Pick-up log | `hud/pickup/PickupLog`, `PickupEntry`, `PickupMergeKeys`, `PickupLayout` (pure) | Bounded indexed aggregation and geometry |
| Pick-up I/O | `hud/pickup/PickupSources`, `mixin/*`, `PickupHud`, `PickupText`, `render/*` | Take packet and receipts in, cached text and faded sprites out |
| Effects | `hud/effects/EffectGridLayout`, `EffectWidgetMath` (pure), `EffectArrangement` | Grid, durations, blink, blacklist; rebuild-on-change cache |
| Effects UI | `hud/effects/HudEffects`, `ScreenEffects`, `EffectWidgetRenderer` | Replace vanilla HUD and inventory effect drawing, tooltips, viewer areas |
| Hearts | `hud/health/HeartLayout` (pure), `HeartSprites`, `HealthHud` | Row/colour stacking, palette sprites, the health layer |
| Heart atlas | `hud/health/atlas/TintedHeartSource`, `HeartTint` (pure) | Tinted variants of the active pack's hearts at resource load |
| Magnet HUD | `hud/magnet/MagnetPick`, `MagnetLayout` (pure), `MagnetScanner`, `MagnetHud` | Active Ender IO Electromagnet found by id, `enderio:toggled` and the item energy capability; cached widget |
| Food | `hud/food/FoodMath`, `FlashAlpha` (pure), `HeldFood`, `FoodSnapshotState`, `FoodHud`, `FoodTooltips`, `FoodDebugText` | Estimates, previews, overlays, tooltips, F3 |
| Enchantments | `tooltips/enchantments/DescriptionKeys` (pure), `EnchantmentDescriptions`, mixins | Key convention, cached lookup, tooltip insertion |
| Advancements | `screens/advancements/AdvancementScreens`, `BigAdvancementsScreen`, `TabContents`, `EntryWidget`, `EntryTooltip`, painters, `layout/*` (pure) | Swap in the full-size screen; incremental layout on advancement updates |
| Key binds | `screens/controls/ControlsScreens`, `SearchableKeyBindsScreen`, `KeyIndex`, `KeySearchQuery`, `KeyEntryFilter` (pure), `FreeKeysList` | Search, filters, sort, free keys, reset all over vanilla's own entries |
| Gestures | `inventory/gestures/MouseGestures`, `ScreenSlots`, `GesturePolicy`, `DragState`, `WheelMover` (pure) | Drag and wheel item moves through vanilla clicks only |
| Recipe-book button | `inventory/recipebook/RecipeBookButton`, `RecipeBookSettings` | Hides the vanilla button on crafting screens (EMI and JEI replace it) |
| Inventory sidebar | `inventory/sidebar/SidebarButton`, `SidebarLayout` (pure), `SidebarSettings`, `SidebarWidget`, `InventorySidebar` | Command buttons beside the inventory, gated by the server's command tree |
| First-install defaults | `options/defaults/KeyDefaults` (pure), `FirstInstallDefaults`, mixins | `config/defaultoptions/` keys, options.txt and servers.dat |
| Resource-pack policy | `options/resourcepacks/PackPolicy` (pure), `PackOverrides`, mixins | Default selection, required/compatible overrides, reload fallback |
| Equipment panel | `inventory/equipment/EquipmentScreen`, `EquipmentView`, `EquipmentPainter`, `EquipmentControls`, `EquipmentVisibilityEditor`, `EquipmentDescription`, `EquipmentEntry`, `EquipmentLayout`, `EquipmentViewport`, `EquipmentInteractionPolicy`, `EquipmentRecipeTransferLayout` (pure), `EquipmentSettings` | Presentation over Tweaks' equipment menu: places its slots, draws the panel, routes input, edits visibility |
| Cosmetic armour display | `inventory/cosmeticarmor/CosmeticArmorState`, `CosmeticArmorRenderPolicy` (pure), `CosmeticArmorRenderScope`, `CosmeticArmorRendering`, `CosmeticArmorSettings`, `mixin/PlayerRendererMixin` | Draws own and other players' cosmetic armour by swapping the armour list around the player render |
| Curios entry | `integration/curios/CuriosEquipmentIntegration`, `mixin/CuriosClientEventHandlerMixin`, `mixin/CuriosButtonMixin` | Replace only Curios's opening request with the panel's, when available |
| Integrations | `integration/tweaks/TweaksBridge`, `EquipmentTweaksBridge`, `CosmeticArmorTweaksBridge`, `jei/*`, `emi/*` (incl. `EquipmentEmiPlugin`), `enderio/EnderScreenDepth`, `professions/*`, `thirst/*` | Optional mods, each loaded only when present |

## Dependency direction

`mixin` -> feature handlers -> pure layout/math classes -> settings records. Feature packages read
`config/ClientConfig` snapshots. `hud/food/FoodHud` uses `hud/health/HealthHud` for the coloured health
preview (one direction only). `integration/*` depends on features, never the
reverse; `TweaksBridge` hands `PickupSources` and `FoodSnapshotState` methods to Evil Eye Tweaks; `EquipmentTweaksBridge`
hands it the panel's screen factory and receives its menu description, open request and visibility sender;
`CosmeticArmorTweaksBridge` hands it the `CosmeticArmorState` sink. The panel reuses `inventory/sidebar`
reservations; gestures, effects and the sidebar read `EquipmentView`.

## Structural notes

- `inventory/` holds five features (gestures, recipebook, sidebar, equipment, cosmeticarmor); the equipment
  panel is the largest package and keeps geometry, viewport and interaction rules in pure classes.
- The package root holds ten entries; the four HUD features were grouped under `hud/` in 0.2.0 to keep it
  readable. `config/` holds one section class per large feature; short sections share `SmallSections`.


## Inventory actions (0.5.1)

inventory/sorting/ owns SortOrder (pure facts/comparator), ComponentOrder (supported component values), CreativeOrderCache (search catalog and localized facts) and InventorySortInput (key/mouse dispatch). integration/tweaks/SortTweaksBridge is the JDK/Minecraft-only sort-v1 IMC handoff. The existing gestures accessor is reused without new mixins.

`SortRequestState` guards single-use sort tokens by menu/connection session. `ActionRailPresence`
keeps known controls in place during token renewal. `integration/dank/` owns the client sync policy
and loader-gated `mixin/DankInventoryMixin`, which prevents client auto-sort during slot writes.

ActionRail and ActionRailLayout own unified action widgets and exact viewer exclusions in inventory/actionrail/. ActionRailSettings and config/ActionRailSection provide placement settings. AutoRefillClient and AutoRefillClientState own negotiated GUI-suspended preferences in inventory/refill/. Their loader-gated IMC callbacks live in integration/tweaks/, and RefillSection/TransferSection own config.


## Settings screen (0.6.0)

`screens/settings/` composes the screen and collision-safe pause entry. `catalog/` discovers spec leaves and authored labels; `model/` owns drafts, validation, conflicts and global search; `layout/` owns responsive rectangles and numeric conversion; `widgets/` owns navigation, controls and ordered lists; `render/` owns original panels and descriptions; `local/` batches Client saves. `integration/settings/` exposes only the local CLIENT spec; `integration/tweaks/TweaksSettingsBridge` adapts authoritative remote providers through JDK-only IMC. `hud/pickup/PickupPresentationPolicy` invalidates cached text on config generation changes without resetting lifetimes.

`tools/settings/SettingsPreview.java` renders headless Java2D review PNGs using the shipped SettingsLayout rectangles and row geometry. It is a layout preview, not an in-game capture.

`tools/actionrail/ActionRailPreview.java` renders a headless chest illustration using the shipped rail geometry; it is not an in-game capture.

## Stable feedback (0.8.0)

- `hud/fps/` owns the optional FPS layer, immutable settings and bounded sample/format/position math; `config/FpsSection` feeds the discovered settings catalog.
- `integration/interstellaris/` owns the loader gate and null-camera policy; its exclusive `mixin/` package guards ShipGravity orientation.
- `integration/tweaks/EquipmentTweaksBridge` is the sole incoming IMC lifecycle consumer, including remote settings.
- `screens/settings/SettingsScreens` records pause diagnostics and keeps an inert entry registered until collision-free placement is possible.

## Transfer click modes (0.9.0)

inventory/actionrail/TransferClick owns the pure Shift-to-mode rule. ActionRail samples Shift at
activation; integration/tweaks/TransferTweaksBridge serializes direction and mode through the optional
v2 IMC callback. TransferClickTest and TransferTweaksBridgeTest cover the mapping and payload.
