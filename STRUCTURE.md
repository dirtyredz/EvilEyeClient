# STRUCTURE - Evil Eye Client

Code map. Behaviour: [FEATURES.md](FEATURES.md). Design: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

<!-- Last full review: never -->

## Layout

Package root `src/main/java/io/github/dirtyredz/evileyeclient/`; every bullet below spells out its full path so the placement hook can match it.

- `src/main/java/io/github/dirtyredz/evileyeclient/` — mod entry (`EvilEyeClient`) and client registration (`ClientBootstrap`); no feature logic
- `src/main/java/io/github/dirtyredz/evileyeclient/config/` — the client config spec (`ClientConfig`), colour parsing, `StringChoice` (enum names stored as validated strings, choice metadata for the settings catalog) and `SmallSections`
- `src/main/java/io/github/dirtyredz/evileyeclient/config/sections/` — one `*Section` class per large feature, each building its spec leaves and reading an immutable settings snapshot
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/` — experimental-warning settings
- `src/main/java/io/github/dirtyredz/evileyeclient/warnings/mixin/` — create-world and open-world prompt seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/placement/` — pure settings, target geometry and sequence policy; common read-only PlacementRay; client reach-around, placement/breaking controllers and input lifetime
- `src/main/java/io/github/dirtyredz/evileyeclient/placement/mixin/` — two client-only repeat-delay accessors
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/` — in-game status displays; its only code is the shared `ScreenCorner` (corner-to-edge math for every overlay that grows from a screen corner)
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/` — pick-up log model, layout, sources, text, presentation policy and HUD layer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/render/` — entry sprites and the fade buffer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/pickup/mixin/` — take-packet seam; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/effects/` — effect widget settings, grid layout, arrangement cache, renderer, HUD and screen handlers
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/effects/StorageScreenPolicy` hides effect widgets on known storage screens (list lives in `integration/storage/StorageScreens`)
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/effects/mixin/` — menu-type accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/health/` — heart palettes, layout and the health layer
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/health/atlas/` — GUI atlas source deriving tinted hearts; pixel tint math
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/magnet/` — Electromagnet charge widget: pick and layout (pure), scanner, HUD layer, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/food/` — food math, held-food query, HUD layers, tooltips, F3 line, server snapshot state
- `src/main/java/io/github/dirtyredz/evileyeclient/hud/fps/` — optional FPS layer, immutable settings, bounded sample/format/position math
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/` — description keys, lookup cache, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/tooltips/enchantments/mixin/` — tooltip seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/advancements/` — full-size advancements screen, tabs, widgets, tooltip, painters, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/advancements/layout/` — pure window, tab, criteria, line and scroll math
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/controls/` — searchable Key Binds screen, binding index, query and filter (pure), free-keys list
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/controls/mixin/` — Key Binds screen and entry accessors; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/` — the settings screen composition and the collision-safe pause entry (`SettingsScreens` records diagnostics and keeps an inert entry until placement is collision-free)
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/catalog/` — discovers spec leaves and authored labels
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/layout/` — responsive rectangles, sidebar hit boxes, pause-button placement, numeric conversion (pure)
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/local/` — batched saves of the local Client config
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/model/` — drafts, validation, conflicts and global search
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/render/` — original panels, colour swatches and descriptions
- `src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/widgets/` — navigation, compact controls, ordered lists, the pause-only `LogoButton`
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/` — equipment panel, exactly ten entries: `EquipmentScreen` over Tweaks' menu, `PanelStorageScreen` (the Ender and Trash Can host over Tweaks' storage menu; takes a typed `Description`, parsed in `integration/tweaks/EquipmentStorageTweaksBridge`; names no Tweaks type; the Backpack host is `PanelBackpackScreen` under `integration/storage/sophisticated/panel/`), `EquipmentView` with its `Holder` interface (what other features may read about an open panel screen), plus seven folders
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/info/` — attributes and effects tab: panel (reads attributes and live effects), per-column viewport and scroll math (pure), scrolling panel, formatting
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/layout/` — pure panel geometry: layout, growing slot grid, `PanelTab` (every strip tab: Equipment, Cosmetics, Info, Backpack, Ender, plus the Trash destination that is never a strip tab) versus `EquipmentTab` (only the three equipment-menu views that lead the strip, with the strip constants `FRAME_TOP`, `WIDTH`, `PITCH`, `MARGIN`; `PanelTab` adds the storage tabs to them), `EquipmentTabPolicy` (visible order, fallback), `EquipmentStrip` (tabs by visible index), `EquipmentStorageLayout` (storage-tab grid and scroll), the Backpack layouts (in `backpack/`, below), `PanelActionLayout` (pure: the in-panel action area and the trash button rectangle), curio viewport, EMI recipe-transfer layout
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/layout/backpack/` — the Backpack tab's pure geometry, split out of `layout/` at its file cap: `BackpackControlsLayout` (full-height vertical dock with height-based paging, its separate rail column and the open upgrade tab's viewport) and `BackpackSettingsLayout` (settings dock/grid geometry and scroll limits)
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/navigation/` — how the panel is entered and switched, and what the three panel screens share: `EquipmentPanel` (the one `register()` entry point and the embedded-storage seam, including `embeddedStorageNegotiated()`), `StorageTabSource` (port the integration bridge implements: availability, icon per `PanelTab`, `request(target)`), `PanelOpener` (port: panel menu available, `request()`; installed through `EquipmentPanel.useOpener`), `EquipmentSettings` (the panel's settings record, read by `config/sections/EquipmentSection`), `PanelShell` (composed helper: strip state and buttons, `opened`, tab-set rebuild, frame paint, `removed` cleanup), `PanelTabState` (which tabs are visible and their icons), `PanelTrashAction` (the panel's trash button logic: embedded Trash Can or `/trashcan` fallback), `EquipmentPanelTabs` (strip buttons and selection), `EquipmentEntry` (`tryOpen`, through the opener port), `PanelTransitions` (pure pending-switch state), `InventoryKeyInterceptor`; imports nothing from `integration/`
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/menu/` — everything about the panel's menus: description, slot placement (`EquipmentSlotPlacer` moves slots; `SlotClassification` records kind and on-screen state per `Slot.index` for any panel screen; `PanelStorageSlotPlacer` is only the storage-list mapping), interaction policy (pure; slot kinds include UPGRADE and DISPOSAL), `StorageSlots`, visibility editor
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/paint/` — `PanelTheme` (immutable palette record: DEFAULT teal, TRASH red), panel frame, labels and scrollbar (`EquipmentPanelPainter`), placeholder and inactive-slot states (`SlotStatePainter`), attached tab buttons (`EquipmentTabButton`), the in-panel button (`PanelActionButton`), the storage tabs' shared painting (`PanelStoragePainter`: model, storage rows, inventory blocks, scrollbar)
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/slotgrid/` — slot group art: cell parity, outline rects, curio split and `SlotGroups` (pure) and the blits that draw them
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/equipment/mixin/` — slot position accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/cosmeticarmor/` — cosmetic armour display: per-player state, render policy (pure), render scope, glue, settings
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/cosmeticarmor/mixin/` — player renderer wraps; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/gestures/` — mouse drag and wheel gestures: pure policy, drag and wheel planning, the screen adapter
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/gestures/mixin/` — container-screen accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/recipefill/` — `RecipeFillRequestState` (pure: one pending recipe fill per menu and connection, last refusal)
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/recipebook/` — recipe-book button hiding and its setting
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/recipebook/mixin/` — image-button accessor; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/sidebar/` — sidebar buttons beside the inventory: button commands and grid placement (pure), settings, widget, screen adapter
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/storagetabs/` — storage tab squares: on the vanilla inventory screen (row above or below), and on the equipment panel's strip only as the fallback when embedded storage is unavailable; tab ids and visibility policy, layout (pure; strip slots come from `inventory/equipment/layout/EquipmentStrip`), widget, the screen adapter. Reads `equipment/layout` (geometry) and `equipment/paint` (`PanelTheme.DEFAULT`)
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/actionrail/obstacles/` — `ScreenObstacles`: the one collector of what occupies a container screen's margins (widgets, effects, sidebar, optionally slots) for the rail and the tabs
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/actionrail/` — unified action rail beside container screens: widgets, exact viewer exclusions, presence across token renewal, the pure Shift-to-mode `TransferClick`; grouping parent of the rail's cluster: `actions/`, `refill/`, `sorting/` and `obstacles/` below
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/actionrail/actions/` — action eligibility facts (policy) and connection-local request bookkeeping (state)
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/actionrail/refill/` — negotiated, GUI-suspended auto-refill client preferences and state
- `src/main/java/io/github/dirtyredz/evileyeclient/inventory/actionrail/sorting/` — `SortOrder` (pure facts and comparator), `ComponentOrder`, `CreativeOrderCache`, `InventorySortInput` (key/mouse dispatch), `SortRequestState` (single-use token guard)
- `src/main/java/io/github/dirtyredz/evileyeclient/options/defaults/` — first-install key, options and server-list defaults (pure key rules plus the applier)
- `src/main/java/io/github/dirtyredz/evileyeclient/options/defaults/mixin/` — options-load and key-mapping seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/options/resourcepacks/` — resource-pack policy (pure parser) and its application
- `src/main/java/io/github/dirtyredz/evileyeclient/options/resourcepacks/mixin/` — pack, repository, options and reload-failure seams; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/` — loader-gated adapters, one folder per mod below; `tweaks/` is the inter-mod hand-off to Evil Eye Tweaks (pick-up, food, equipment, equipment storage, cosmetic armour, sort, transfer, refill, settings); `emi/` (exclusion areas, equipment recipe fill; `emi/mixin/` JEI-bridge slot lookup), `jei/`, `enderio/` (screen z-leak guard), `professions/` (JEI villager category) and `thirst/` (Thirst Was Taken overlays) hold the rest
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/tweaks/` — the inter-mod hand-off to Evil Eye Tweaks, one bridge per contract; `RecipeFillTweaksBridge` (0.14.0) takes the recipe fill preview/availability/request callbacks and sends the status sink
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/emi/` — EMI plugins (exclusion areas, `EquipmentEmiPlugin` fallback 2x2 fill) and the recipe fill: `CarriedRecipeFillHandler`, `RecipeFillRecipes` (backing ids), `RecipeFillRouting` (pure), `EmiMixinGate`, `RecipeFillDiagnostics` (handler-choice and request logging), `RecipeFillRefresh` and `RecipeFillRefreshTick` (re-run the fill preview after the craft window changes)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/emi/mixin/` — `JemiRecipeHandlerMixin` (JEI-bridge slot lookup) and `EmiRecipeFillerMixin` (fill handler selection); nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/` also holds `ViewerExclusions`, the one list of our rectangles EMI and JEI adapters hand to the viewers, and `OptionalClientMixinGate`, the shared `IMixinConfigPlugin` base for every optional-mod mixin config (client-only plus one required mod id; subclasses `EmiMixinGate`, `SophisticatedMixinGate`, `DankMixinGate`, `InterstellarisMixinGate`, `RailwaysMixinGate` supply only the id and any per-mixin `appliesTo` rule)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/curios/` — Curios slot stacks for the magnet widget; entry routing from Curios's key and inventory button to the equipment panel (names no Curios type)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/curios/mixin/` — `@Pseudo` wraps on Curios's key handler and inventory button; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/` — storage-mod integrations: `StorageScreens` is the single pure list of known storage-screen class prefixes (Sophisticated, Dank, EnderChests; `isSophisticated` walks superclasses); `ReflectionWarnings` logs one WARN per failed reflective lookup in the Sophisticated and EnderChests adapters
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/dank/` — client sync policy and mixin gate for Dank storage
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/sophisticated/` — `EmbeddedBackpackScreens` (loader-gated Backpack factory and settings-open interception), `SettingsReturnSwap` (settings-return native-screen swap and its `[EvilEye/settings-return]` log) with pure `SettingsReturnPolicy`, `BackpackSettingsTransition` (pure source/connection/UUID/timeout guard for opening settings; compile-only Sophisticated dep); `SophisticatedMixinGate` (client + Sophisticated Core only); `SophisticatedTabs`: reflective read of Sophisticated Core screens' attached tab rectangles for the action rail; `BackpackOpener`: reflective find/open of the backpack its open key would open
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/sophisticated/panel/` — the Backpack tab (0.15.0): `PanelBackpackScreen` (a `StorageScreenBase` host; lifecycle and input routing), `BackpackUpgradeControls` (dock widgets, native enable switches, tab launchers), `BackpackUpgradeViewport` (open upgrade tab placement and scrolling), `BackpackUpgradeSlots` (both slot collections), `BackpackPanelHost` (marker the seams test); `TabControllerViewport` (shared by both tab hosts: detached-child movement, clipped drawing, visibility-scoped input), `PanelBackpackSettingsScreen` (native settings menu host: lifecycle and callbacks only), `SettingsDockViewport` (vertical category dock: discovery, stacking, scrolling, scrollbar, routed input), `SettingsGhostSlots` (ghost-slot paging and placement), `BackpackSettingsPanelHost` (settings seam marker)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/sophisticated/mixin/` — `StorageScreenBaseMixin` and `SettingsScreenMixin` (host-only seams), `SettingsScreenAccess` (templates), and the accessors `StorageScreenBaseAccess`, `SettingsTabBaseAccess`, `UpgradeSettingsTabAccess`; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/enderchests/` — `PouchOpener`: reflective find/open of the Ender Pouch its open-pouch key would open
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/storage/dank/mixin/` — `DankInventoryMixin`, preventing client auto-sort during slot writes; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/jei/` — `ScreenAreasJeiPlugin`, the JEI exclusion areas
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/enderio/` — `EnderScreenDepth`, the Ender IO screen z-leak guard
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/professions/` — the JEI villager-profession category and its recipes (`ProfessionsJeiPlugin`, `ProfessionCategory`, `ProfessionRecipe(s)`, `VillagerRenderCache`)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/thirst/` — Thirst Was Taken overlay and tooltip adapters
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/interstellaris/` — loader gate and null-camera policy
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/interstellaris/mixin/` — ShipGravity orientation guard; nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/railways/` — loader gate and `NonConflictingKeys` (typed `exempt(KeyMapping, KeyMapping)`; reflective read of Railways' exempt key set kept private)
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/railways/mixin/` — `KeyEntryConflictMixin` (Controls-screen conflict rule); nothing else may live here
- `src/main/java/io/github/dirtyredz/evileyeclient/integration/settings/` — exposes only the local CLIENT spec to the settings screen (`OwnedConfigDiscovery`); remote providers arrive through `tweaks/TweaksSettingsBridge`
- `src/main/resources/` — `META-INF/neoforge.mods.toml`, one mixin config per feature, lang, generated textures, `assets/minecraft/atlases/gui.json`, `assets/appleskin/` (re-skinnable default food sheet)
- `src/test/java/io/github/dirtyredz/evileyeclient/` — pure JUnit tests mirroring the feature packages
- `src/test/java/com/enderio/` — third-party stub: a minimal `EnderContainerScreen` so Ender IO class prefixes can be tested without the mod
- `src/test/java/net/p3pp3rf1y/` — third-party stub: `sophisticatedtest/FakeScreen` for the Sophisticated screen-class tests
- `src/gameTest/java/io/github/dirtyredz/evileyeclient/` — dedicated-server GameTests (`GameTestFixtures` at the root, one class per feature); never in the release jar
- `src/gameTest/resources/` — the `empty` GameTest structure
- `tools/textures/` — the texture generator (run by hand; output is committed), including the shared pause/mod-list eye logo
- `tools/settings/` — `SettingsPreview`: headless Java2D review PNGs using the shipped settings layout rectangles (a layout preview, not an in-game capture)
- `tools/actionrail/` — `ActionRailPreview`: headless chest illustration using the shipped rail geometry (not an in-game capture)
- `docs/` — architecture, decisions, gotchas, upstream contracts, release notes
- `.github/`, `.ci/`, `gradle/`, `gradlew*`, `.gitattributes`, `.gitignore`, `tools/test-world/datapack/` — synced workspace tooling; edit `tools/mod-template/` in the workspace and sync

## Components

| Component | Files | Responsibility |
|---|---|---|
| Bootstrap | `EvilEyeClient`, `ClientBootstrap` | Client-only registration of config, listeners, layers and keys |
| Config | `config/ClientConfig`, `config/sections/*Section`, `SmallSections`, `ConfigColors`, `StringChoice` | Spec, reload, immutable snapshots, generation counter |
| Screen corner | `hud/ScreenCorner` (pure) | One corner enum (`TOP_LEFT`… names are config values) with `right()`, `bottom()` and `anchorX/Y`; used by FPS, pick-up log, sidebar and the four magnet corners |
| Warnings | `warnings/mixin/*` | Skip experimental prompts without touching world data |
| Pick-up log | `hud/pickup/PickupLog`, `PickupEntry`, `PickupMergeKeys`, `PickupLayout` (pure) | Bounded indexed aggregation and geometry |
| Pick-up I/O | `hud/pickup/PickupSources`, `mixin/*`, `PickupHud`, `PickupText`, `render/*` | Take packet and receipts in, cached text and faded sprites out |
| Effects | `hud/effects/EffectGridLayout`, `EffectWidgetMath` (pure), `EffectArrangement` | Grid, durations, blink, blacklist; rebuild-on-change cache |
| Effects UI | `hud/effects/HudEffects`, `ScreenEffects`, `EffectWidgetRenderer` | Replace vanilla HUD and inventory effect drawing, tooltips, viewer areas |
| Hearts | `hud/health/HeartLayout` (pure), `HeartSprites`, `HealthHud` | Row/colour stacking, palette sprites, the health layer |
| Heart atlas | `hud/health/atlas/TintedHeartSource`, `HeartTint` (pure) | Tinted variants of the active pack's hearts at resource load |
| Magnet HUD | `hud/magnet/MagnetPick`, `MagnetLayout` (pure), `MagnetScanner`, `MagnetHud` | Active Ender IO Electromagnet found by id, `enderio:toggled` and the item energy capability; cached widget |
| FPS | `hud/fps/FpsMath` (pure), `FpsSettings`, FPS layer | Last 60 one-second samples, formatting and corner position |
| Food | `hud/food/FoodMath`, `FlashAlpha` (pure), `HeldFood`, `FoodSnapshotState`, `FoodHud`, `FoodTooltips`, `FoodDebugText` | Estimates, previews, overlays, tooltips, F3 |
| Enchantments | `tooltips/enchantments/DescriptionKeys` (pure), `EnchantmentDescriptions`, mixins | Key convention, cached lookup, tooltip insertion |
| Advancements | `screens/advancements/AdvancementScreens`, `BigAdvancementsScreen`, `TabContents`, `EntryWidget`, `EntryTooltip`, painters, `layout/*` (pure) | Swap in the full-size screen; incremental layout on advancement updates |
| Key binds | `screens/controls/ControlsScreens`, `SearchableKeyBindsScreen`, `KeyIndex`, `KeySearchQuery`, `KeyEntryFilter` (pure), `FreeKeysList` | Search, filters, sort, free keys, reset all over vanilla's own entries |
| Settings screen | `screens/settings/*` (see Layout) | One screen over the local spec and Tweaks' remote providers |
| Gestures | `inventory/gestures/MouseGestures`, `ScreenSlots`, `GesturePolicy`, `DragState`, `WheelMover` (pure) | Drag and wheel item moves through vanilla clicks only |
| Recipe-book button | `inventory/recipebook/RecipeBookButton`, `RecipeBookSettings` | Hides the vanilla button on crafting screens (EMI and JEI replace it) |
| Inventory sidebar | `inventory/sidebar/SidebarButton`, `SidebarLayout` (pure), `SidebarSettings`, `SidebarWidget`, `InventorySidebar` | Command buttons beside the inventory, gated by the server's command tree |
| Storage tabs | `inventory/storagetabs/StorageTab`, `StorageTabPolicy`, `StorageTabLayout` (pure), `StorageTabWidget`, `StorageTabs` | Backpack and Ender Pouch squares: a row above or below the vanilla inventory (`place`); on the panel's strip (`inStrip`) only as the legacy fallback without embedded storage; targets via `integration/storage/*Opener`; the strip fallback test is `EquipmentPanel.embeddedStorageNegotiated()`, rectangles shared with EMI and JEI |
| Panel navigation | `inventory/equipment/navigation/*` (`EquipmentPanel`, `PanelShell`, `PanelTabState`, `EquipmentPanelTabs`, `PanelTrashAction`, `StorageTabSource`), `layout/PanelTab`, `EquipmentTabPolicy`, `EquipmentStrip` | One strip over three screens, local vs server tab switches, pending transitions (including the Trash destination), the in-panel trash button, per-screen theme, inventory-key interception; the shell is composed into each screen, the storage seam is a port the integration implements |
| Embedded storage | `inventory/equipment/PanelStorageScreen` (Ender, Trash), `integration/storage/sophisticated/panel/*` (Backpack), `menu/StorageSlots`, `menu/PanelStorageSlotPlacer`, `menu/SlotClassification`, `paint/PanelStoragePainter`, `layout/EquipmentStorageLayout`, `layout/backpack/BackpackControlsLayout`, `PanelActionLayout` (pure), `integration/storage/sophisticated/EmbeddedBackpackScreens`, `integration/tweaks/EquipmentStorageTweaksBridge`, `EmbeddedStorageTabs` (the `StorageTabSource`) | Backpack, Ender and Trash Can inside the panel over Tweaks' `equipment_storage` menu; screen chosen by the description's Kind (backpack, ender, trash); publishes the rail's in-panel action area; the Backpack tab adds Sophisticated's upgrade dock and upgrade tabs |
| Action rail | `inventory/actionrail/*`, `actionrail/actions/*`, `actionrail/refill/*`, `actionrail/sorting/*`, `actionrail/obstacles/*` | Unified sort/transfer/refill widgets, single-use sort tokens, client sync policy; outside the container, or inside the panel's action area on storage screens (`ActionRailLayout.placeInside`) |
| First-install defaults | `options/defaults/KeyDefaults` (pure), `FirstInstallDefaults`, mixins | `config/defaultoptions/` keys, options.txt and servers.dat |
| Resource-pack policy | `options/resourcepacks/PackPolicy` (pure), `PackOverrides`, mixins | Default selection, required/compatible overrides, reload fallback |
| Equipment panel | `inventory/equipment/EquipmentScreen`, `PanelStorageScreen`, `EquipmentView`, `navigation/*`, `menu/*`, `layout/*`, `info/*`, `paint/*`, `slotgrid/*` | Presentation over Tweaks' equipment menu: `menu/EquipmentSlotPlacer` places its slots, `paint/EquipmentPanelPainter` draws the chrome in the screen's `PanelTheme`, the screen routes input |
| Cosmetic armour display | `inventory/cosmeticarmor/CosmeticArmorState`, `CosmeticArmorRenderPolicy` (pure), `CosmeticArmorRenderScope`, `CosmeticArmorRendering`, `CosmeticArmorSettings`, `mixin/PlayerRendererMixin` | Draws own and other players' cosmetic armour by swapping the armour list around the player render |
| Curios entry | `integration/curios/CuriosEquipmentIntegration`, `mixin/CuriosClientEventHandlerMixin`, `mixin/CuriosButtonMixin` | Replace only Curios's opening request with the panel's, when available |
| Tweaks hand-off | `integration/tweaks/TweaksBridge` (enqueue and the one receive loop), `EquipmentTweaksBridge` (installs `TweaksPanelOpener` as the panel's `PanelOpener`), `EquipmentStorageTweaksBridge` (registers `EmbeddedStorageTabs` into the panel), `CosmeticArmorTweaksBridge`, `SortTweaksBridge`, `TransferTweaksBridge`, `RefillTweaksBridge`, `TweaksSettingsBridge` | Each bridge owns its feature's messages; `TweaksBridge.process` checks the sender, offers each message to every bridge's `accept` and warns on unknown ones |
| Other integrations | `jei/*`, `emi/*` (incl. `EquipmentEmiPlugin`), `enderio/EnderScreenDepth`, `professions/*`, `thirst/*`, `storage/dank/*`, `interstellaris/*`, `railways/*` | Optional mods, each loaded only when present |

## Dependency direction

`mixin` -> feature handlers -> pure layout/math classes -> settings records. Feature packages read
`config/ClientConfig` snapshots. `hud/food/FoodHud` uses `hud/health/HealthHud` for the coloured health
preview (one direction only). `hud/ScreenCorner` is a leaf every overlay package may use. `integration/*`
depends on features, never the reverse; `TweaksBridge` hands `PickupSources` and `FoodSnapshotState` methods
to Evil Eye Tweaks; `EquipmentTweaksBridge` hands it the panel's screen factory and receives its menu
description, open request and visibility sender; `CosmeticArmorTweaksBridge` hands it the `CosmeticArmorState`
sink. `inventory/storagetabs` reads `equipment/layout` and `equipment/paint` (strip slots, `PanelTheme.DEFAULT`), never the reverse. `navigation/` and the screens at the root of `equipment/` sit above `layout/`, `paint/` and `menu/`; `navigation/` imports nothing from `integration/` (it owns the `StorageTabSource` and `PanelOpener` ports; `integration/tweaks/EquipmentStorageTweaksBridge` registers the storage implementation through `EquipmentPanel.useStorage` and `EquipmentTweaksBridge` the opener through `EquipmentPanel.useOpener`). One older pair remains: `EquipmentScreen` and `EquipmentTweaksBridge` still import each other (filed as dk-deeedd49); `PanelShell` is composed into the three screens (no shared base class, `BackpackScreen` is fixed); and `EquipmentView.Holder` is how gestures, sidebar, effects and EMI/JEI areas follow the storage screens. The panel reuses `inventory/sidebar` reservations; gestures, effects and the sidebar read `EquipmentView`.
Inside the panel: `EquipmentScreen` -> `menu/` and `paint/` -> `layout/`; `layout/` is a leaf (pure geometry, nothing else in the panel; `EquipmentStrip` owns the tab strip and its free slots); `slotgrid/` reads it (`SlotGroups` builds the groups from the grid's cell rects), never the reverse.

## Structural notes

- The package root holds eleven entries (nine feature folders plus `EvilEyeClient` and `ClientBootstrap`); the
  four HUD features were grouped under `hud/` in 0.2.0. A further grouping parent is still open.
- `config/sections/` holds thirteen section classes (one per large feature); short sections share `SmallSections`.
- `inventory/equipment/` holds ten entries (three files: `EquipmentScreen`, `EquipmentView`, `PanelStorageScreen`; seven folders: `info`, `layout`, `menu`, `mixin`, `navigation`, `paint`, `slotgrid`); `navigation/` was extracted to keep it there and the single-file `storage/` folded away (`PanelStorageScreen` sits beside `EquipmentScreen`). The 0.15.0 Backpack host lives under `integration/storage/sophisticated/panel/` (it names Sophisticated types), and its shared painting and placement were extracted into `paint/` and `menu/` rather than added to the root.
- `layout/` holds ten files plus the `backpack/` folder (cap twelve); the Backpack layouts moved into `backpack/` when it reached the cap, so split further by screen before adding more.
- `inventory/` holds eight child folders; the action cluster (`actions/`, `refill/`, `sorting/`, `obstacles/`) nests under `actionrail/` (nine entries).
- Open: `EquipmentPanel` and `PanelTabState` reach each other inside `navigation/` (registry holder and its reader); acceptable at this size, split the holder out if it grows.
- Tests for the embedded tabs: `EquipmentStorageLayoutTest`, `EquipmentTabPolicyTest`, `PanelTransitionsTest`, `StorageScreensTest`, `EquipmentInteractionPolicyTest` (STORAGE, UPGRADE and DISPOSAL kinds), `PanelActionLayoutTest`, `PanelThemeTest`, `EquipmentInfoLayoutTest` (scroll math), `ActionRailLayoutTest` (inside placement), `BackpackControlsLayoutTest` (dock, rail column, viewport; in `layout/backpack/`), `SlotClassificationTest` (classification by slot index), `SophisticatedSeamsTest` (seams registered, gated, host-scoped).
- The pick-up log, FPS layer and sidebar grow from a `ScreenCorner`; `MagnetSettings.Anchor` keeps its
  `HOTBAR_RIGHT` special case and delegates the four corners (`Anchor.corner()`).
- `tools/settings/SettingsPreview` and `tools/actionrail/ActionRailPreview` are layout previews, not in-game captures.
