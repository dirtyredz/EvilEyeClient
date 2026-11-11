# Architecture

## Client 0.10 presentation

Every slot group (fixed and curio) is drawn by `slotgrid/SlotGroupPainter`, which blits cells and the rounded
outline from the active vanilla inventory texture; `SlotGroupArt` owns the UV choice and `SlotGroups` picks the
groups from the grid layout. Layout and input do not depend on the theme. `paint/SlotStatePainter` adds the
placeholder and inactive-curio states, and `paint/EquipmentPanelPainter` the panel frame and labels.

The equipment tab changes only slot coordinates and the `EquipmentView` on-screen mask; menu indices,
crafting ranges, IMC requests and authoritative visibility remain unchanged. `EquipmentGridLayout` grows
within GUI bounds and tests reservations before placement. Inactive tab/page slots move off-panel and
tab/page changes clear drag state. The info adapter uses registered attributes present on the player and
active `MobEffectInstance`s; server-only values unavailable to the client cannot be inferred.

The existing outer bounds include a 24-pixel top tab strip; the frame begins beneath it with an open join
under the selected tab. Placement, viewer exclusions and click-outside bounds continue to include tabs.
Information has no visible menu slots: `EquipmentGridLayout.fixed` returns null and relocation moves all
slots off-panel. `EquipmentInfoLayout` divides the usable height between separate attribute/effect columns,
no footer. Each column scrolls independently (0.13.0): `EquipmentInfoLayout` is pure viewport math (offset clamp, a row per wheel notch, visible range, clipped hit test, scrollbar track/thumb, drag offset) and `EquipmentInfoPanel` owns two pixel offsets, re-clamped on every refresh and resize, draws under a scissor and takes wheel, click, drag and release routed by `EquipmentScreen` (which no longer pages the info view; curio paging is unchanged). The screen refreshes information each client tick; effect instances supply live durations
and `MobEffectTextureManager` supplies icons without optional-mod dependencies or HUD filtering.

Settings composition completes `Screen.renderBackground` before drawing panels, text or renderables.
It must not call `Screen.render` afterward, because that applies blur again. List and choice modals use
the same order. The sidebar consumes session providers; it does not fabricate remote providers or grant
editing access. All controls write inert session drafts, and existing per-provider commit/revision and
operator checks still determine Apply. `StringChoice` separates string storage (Jupiter-compatible) from
typed feature snapshots; the catalog obtains allowed names from the same declaration.

## Placement assistance (0.7.0)

PlacementInput owns feature listeners and the application-session toggle. Controllers observe ordinary
interaction events, confirm the local block change on the next tick, then feed PlacementSequencePolicy.
Two neighboring changes establish direction. PlacementRay gates continuation using ordinary range and
outline occlusion; ReachAroundTarget supplies target geometry. Rejection and lifecycle changes discard
pending observations and learned directions. Assisted placement calls MultiPlayerGameMode.useItemOn;
creative breaking clears only its repeat delay before vanilla input. The server validates the existing
packets. Temporary sneaking is restored in finally. No Tweaks protocol or dependency is needed.

## Sides

`EvilEyeClient` is the only `@Mod` class. On a dedicated server it returns immediately, so client
classes are never loaded there; `displayTest = IGNORE_ALL_VERSION` lets clients join servers without
it. On the client, `ClientBootstrap` registers the config, mod-bus listeners (layers, atlas source type,
tooltip factories, reload listener, inter-mod messages) and game-bus listeners. Mixins are declared as
`client` entries, one config per feature.

## Policy and adapters

Each feature splits pure decisions from game glue:

| Feature | Pure (unit-tested) | Glue |
|---|---|---|
| Pick-up | `PickupLog`, `PickupLayout` | `PickupSources` (take packet, receipts), `PickupHud`, `render/*` |
| Effects | `EffectGridLayout`, `EffectWidgetMath` | `EffectArrangement` (cache), `HudEffects`, `ScreenEffects`, `EffectWidgetRenderer` |
| Hearts | `HeartLayout`, `HeartTint`, `HeartSprites` | `HealthHud`, `TintedHeartSource` |
| Enchantments | `DescriptionKeys` | `EnchantmentDescriptions`, two mixins |
| Food | `FoodMath`, `FlashAlpha`, `FoodTooltipLayout` | `HeldFood`, `FoodHud`, `FoodTooltips`, `FoodDebugText` |
| Advancements | `layout/WindowLayout`, `TabPlacement`, `CriteriaList`, `ConnectionLines`, `ScrollMath` | `BigAdvancementsScreen`, `TabContents`, `EntryWidget`, `EntryTooltip`, painters |
| Key binds | `KeySearchQuery`, `KeyEntryFilter` | `SearchableKeyBindsScreen`, `KeyIndex`, `FreeKeysList`, accessors |
| Gestures | `GesturePolicy`, `DragState`, `WheelMover`, `ScrollAccumulator` | `MouseGestures`, `ScreenSlots` |
| First-install defaults | `KeyDefaults` | `FirstInstallDefaults`, options/key-mapping mixins |
| Resource-pack policy | `PackPolicy` | `PackOverrides`, pack/repository/options/reload mixins |
| Professions | `ProfessionRecipes.group` | `ProfessionsJeiPlugin`, `ProfessionCategory`, `VillagerRenderCache` |
| Equipment panel | `layout/EquipmentLayout`, `EquipmentGridLayout`, `EquipmentViewport`, `EquipmentRecipeTransferLayout`, `menu/EquipmentInteractionPolicy`, `slotgrid/SlotGroup`, `info/EquipmentInfoLayout` | `EquipmentScreen`, `EquipmentView`, `menu/EquipmentSlotPlacer`, `menu/EquipmentVisibilityEditor`, `paint/*`, `slotgrid/SlotGroupPainter`, `mixin/SlotPositionAccess` |
| Cosmetic armour | `CosmeticArmorRenderPolicy` | `CosmeticArmorState`, `CosmeticArmorRenderScope`, `CosmeticArmorRendering`, `PlayerRendererMixin` |

GameTests (dedicated server) exercise the common-side glue against real game objects: merge keys on
real stacks, held-food selection and estimates with real players and items, effect filtering/ordering
and cache stability with real effect instances, and description coverage for every registered
enchantment.

## Caching (the performance changes)

- Pick-up log: a `LinkedHashMap` keyed by merge key; merge, move-to-newest and evict-oldest are O(1).
  Each entry caches its composed text and width until it merges again; the inventory is counted only
  then (Pick Up Notifier scanned and front-removed a list and rebuilt per frame).
- Effects: an arrangement signature (effect identity, amplifier, flags, duration plus player age, area,
  config generation) gates re-filtering, sorting and layout; a ticking effect keeps the same signature.
- Hearts: the heart array is recomputed only when health, maximum, absorption, status, or palette change;
  tinted sprites are built once per resource reload.
- Enchantments: resolved description key per (enchantment, level), cleared on resource reload.
- Food: the held-food query runs once per GUI tick and is shared by all layers.
- Advancements: widget positions, tab placement and connection segments are rebuilt only on
  advancement updates (`ClientAdvancements.Listener`) and window resizes.
- Key binds: one index of every binding (name, category, key, unbound, conflicting) per screen open or
  binding change; filtering and sorting are a pass over it.
- Professions: profession-to-workstation pages are built once when JEI registers recipes; one villager
  model per profession, created on first draw and dropped when the world changes.

## Data from the server (Evil Eye Tweaks)

Tweaks owns the optional payloads (`evileye_tweaks:pickup_receipt` and `evileye_tweaks:food_snapshot`)
and their client handlers. Its handlers hand immutable values to sinks this mod registers by
inter-mod message during loading (`integration/tweaks/TweaksBridge`): `Consumer<ItemStack>` for
receipts, `BiConsumer<Float, Float>` for (saturation, exhaustion). Neither mod compiles against the
other. Without Tweaks: no receipts (vanilla take packets still drive the log), and food falls back to
vanilla-synced saturation with exhaustion hidden. Client food data is never written.

Inter-mod messages used (all `java.util.function` values; neither mod compiles against the other):

| Direction | Name | Value | Owner of the adapter |
|---|---|---|---|
| Client to Tweaks | `pickup_receipts`, `food_snapshots` sinks | `Consumer<ItemStack>`, `BiConsumer<Float, Float>` | `TweaksBridge` |
| Client to Tweaks | `cosmetic_armor_display_v1` | `BiConsumer<UUID, CompoundTag>` | `CosmeticArmorTweaksBridge` |
| Client to Tweaks | `equipment_screen_v1` | `Function<AbstractContainerMenu, Screen>` | `EquipmentTweaksBridge` |
| Tweaks to client | `equipment_menu_description_v1` | `Function<AbstractContainerMenu, CompoundTag>` | `EquipmentTweaksBridge` |
| Tweaks to client | `equipment_open_v1` | `BooleanSupplier` | `EquipmentTweaksBridge` |
| Tweaks to client | `equipment_visibility_v1` | `Consumer<CompoundTag>` | `EquipmentTweaksBridge` |

The panel is available only once all three Tweaks-to-client callbacks have arrived; with an older Tweaks the
Curios screen stays.

## Equipment panel (presentation over an owned menu)

Evil Eye Tweaks owns the menu (`evileye_tweaks:equipment`), its payloads and every rule about what a slot
accepts; this mod owns only how it looks and where input goes. The server menu has stable slot identities
(index contract: 0 result, 1-4 grid, 5-8 armour, 9-35 inventory, 36-44 hotbar, 45 offhand, 46-49 cosmetic
armour, 50+ curio pairs), so `EquipmentScreen` is an `AbstractContainerScreen` that, from the menu
description Tweaks supplies (`EquipmentDescription`: ordered curio ids, names, render-toggle capability), moves
each slot to its panel position through `SlotPositionAccess`. All clicks are ordinary container clicks. Curio
slots on inactive tabs/pages are moved off the panel, which is why hidden slots receive no input.
`EquipmentView` publishes bounds, per-index kinds and modal state so the sidebar, gestures and effects can
step aside. `EquipmentGridLayout` owns the growing slot grid (minimum 340x236 including tabs); it keeps
clear of the sidebar's reservations and falls back to Curios when nothing fits. The Visibility editor
is an in-panel modal; it builds the full desired state (armour Show equipment / Show skin, the client-local
"Cosmetics / Real equipment" choice, per-curio-type render flags) and sends it once through the visibility
callback, never slot by slot.

Entry (the inventory key is covered under Panel strip, below): the Curios key (G) and the inventory's Curios button are intercepted, not replaced. Two `@Pseudo`
mixins call `CuriosEquipmentIntegration.tryOpen()` (config enabled, all four Tweaks callbacks present, window fits)
and cancel only Curios's request (the key press is still consumed; the button handler is cancelled before it
clears the cursor or recipe book). Otherwise Curios behaves as before. The Curios client API is not a compile
dependency: `@Pseudo` string targets, and everything about curio slots comes from Tweaks' description.

EMI's recipe fill (`EquipmentEmiPlugin`) targets the 2x2 grid only, fills from inventory/hotbar (9-44), and
refuses recipes larger than 2x2. It is the fallback: with Tweaks 0.14.0 the fill is owned by the recipe fill below, which
also serves JEI recipes through EMI's bridge.

## Panel strip and embedded storage (0.12.0)

Two screens share one panel and one tab strip: `EquipmentScreen` and `PanelStorageScreen` (`inventory/equipment/`, serving the Backpack, Ender and Trash Can tabs).
Each composes a `PanelShell` (`navigation/`: strip state and buttons, the `opened` notice, rebuild when the visible-tab set changes, frame paint, gesture cleanup); it is a helper, not a base class. `PanelTabState` resolves the strip from `EquipmentTabPolicy`
(visible `PanelTab`s: Equipment, Cosmetics, Info always; Backpack and Ender only while the real item exists, with its icon) and
`EquipmentStrip` places tabs by **visible index**, not enum ordinal, so a hidden tab leaves no gap. Equipment/Cosmetics/Info are
**local** switches (same menu, the screen swaps its view); Backpack/Ender are **server** switches: the screen sends a target token
through the bridge, Tweaks resolves the source and swaps the menu without closing the client screen first (no mouse jump; the cursor
stack is carried across). `PanelTransitions` (pure) holds the pending switch: started, opened, rejected (Tweaks answers with the
refused target token), 40-tick timeout, reset on logout; the preferred equipment view is taken once by the next `EquipmentScreen`.

Dependency direction: `navigation/` imports nothing from `integration/`. It owns two ports, `PanelOpener` (panel menu available, open request; `EquipmentEntry` uses it, `integration/tweaks/TweaksPanelOpener` implements it, `EquipmentTweaksBridge` registers it via `EquipmentPanel.useOpener`) and `StorageTabSource` (availability, icon per tab, request), which `integration/tweaks/EmbeddedStorageTabs` implements and `EquipmentStorageTweaksBridge` registers (`EquipmentPanel.useStorage`) when Tweaks is loaded; until then `StorageTabSource.NONE` answers unavailable. `EquipmentPanel.embeddedStorageNegotiated()` is the one predicate for "embedded storage is in play", used by the strip and by `StorageTabs.eligible`; `EquipmentPanel.register()` is the one client-bootstrap entry for the panel's listeners.

Tweaks owns the `evileye_tweaks:equipment_storage` menu. `EquipmentStorageTweaksBridge` hands Tweaks the screen factory and status
sink and receives the menu description (`Protocol`, `Kind` backpack|ender, `Session`, capacity, locked slot), the request sender and
an availability supplier (factory registered and channel negotiated). The screen is chosen by the description's `Kind`.
`EquipmentView.Holder` is the one interface a panel screen implements; `EquipmentView.of(screen)` recognises all three, so the sidebar,
gestures, action rail, sort input, effects (HUD instead of in-screen) and EMI/JEI exclusion areas follow every panel screen.
`EquipmentEmiPlugin` stays registered for the equipment menu type only. `EquipmentInteractionPolicy.Kind` gains STORAGE (automatic
gesture target) and UPGRADE (direct clicks only).

**Inventory key.** `InventoryKeyInterceptor` cancels the `ScreenEvent.Opening` of exactly `InventoryScreen` in survival and requests
the panel (`EquipmentEntry.tryOpen`); a second press while waiting is swallowed. If no panel screen appears within 10 ticks the vanilla
`InventoryScreen` opens once. Creative (infinite items) and spectator, a disabled panel, a missing Tweaks channel and a window too
small all stay vanilla. E with a container open and E/Esc in the panel close as in vanilla; the Curios key opens the same panel.
When embedded storage is unavailable (older Tweaks, no storage mod) the storage squares of 0.11.x remain on the panel's strip.

**Backpack tab (0.15.0).** `EmbeddedBackpackScreens` (loader-gated) builds `PanelBackpackScreen`
(`integration/storage/sophisticated/panel/`), a native-compatible `StorageScreenBase<BackpackContainer>` that keeps
Sophisticated's lifecycle (settings-tab controller, upgrade-change listener, crafting UI part, enable switches, error
overlay, slot clicks) and owns geometry and presentation:
- Sophisticated's protected placement hooks (constructor, resize, upgrade change, settings reload) place the panel's way
  and do nothing before `init` (the constructor runs them before the subclass's fields exist).
- Frame, model, storage and inventory blocks come from `paint/PanelStoragePainter`, slots from
  `menu/PanelStorageSlotPlacer` (the storage-list mapping, shared with `PanelStorageScreen`, which now serves Ender and Trash only) over the generic `menu/SlotClassification` and `EquipmentSlotPlacer.put`, which the upgrade slots and the settings ghost slots use too. Geometry is the
  pure `layout/backpack/BackpackControlsLayout` (dock, rail column, viewport).
- Two slot collections: `menu.slots` (storage, player) and `menu.upgradeSlots` (installation slots, then every upgrade
  tab's slots) numbered after it; `EquipmentView` is keyed by `Slot.index` and sized by `getTotalSlotsNumber()`. Upgrade
  slots are `UPGRADE` kind: direct clicks only, never gesture targets (gestures read `menu.slots` only).
- `BackpackUpgradeControls`: the settings button (placed outside the column since 0.15.9), the dock widgets (launchers that click the native tab icon, pager) and Sophisticated's enable
  switches moved into it. The dock is a full-height single column (0.15.6; reshaped 0.15.9): one contiguous page-level slot block (18 px cells, empty slots included, one outline) with an enable-switch and launcher strip attached beside each slot row, and height-based paging. Since 0.15.9 the column sits 4 px clear of the storage scrollbar (x 289, outline 288) and the settings button lives left of the storage grid, top level with the grid (x 90, y 54; hidden while an open upgrade tab covers it). The rail and trash button keep 5 px (`PanelActionLayout.RIGHT_MARGIN`) from the frame's right edge to make that room; the first slot's y (50) is unchanged. `BackpackControlsLayout.slotBlock` returns plain `Rect` geometry; the screen builds the `SlotGroup` from it. `BackpackUpgradeViewport` (over the shared `TabControllerViewport`): every native tab at one origin, only the open one visible, clipped,
  scrolled by moving it; a widget move never moves slots, so the tab's own `moveSlotsToTab` re-runs after each move.
  `BackpackUpgradeSlots`: installation slots in the dock, the open tab's slots kept only when wholly visible.
- `PanelBackpackScreen.sync` lays everything out again whenever the controller, open tab, its size, scrolls or page change
  (upgrade changes, settings return, resize). Mouse input over a clipped part of the open tab never reaches the tab.
- Scoped seams (`integration/storage/sophisticated/mixin/`, gated by `SophisticatedMixinGate`) act only on
  `BackpackPanelHost`.
- The rail keeps the right edge beside the dock (`setActionArea(area, true)`: no room means no rail, never outside);
  `EquipmentView.reservations()` (dock, the separately placed settings button (0.15.9), open tab) feed `ScreenObstacles`. Native search and sort stay absent.

**Backpack settings (0.15.4).** `EmbeddedBackpackScreens` intercepts only an explicitly requested native
settings screen whose source panel, connection and contents UUID match `BackpackSettingsTransition`.
The replacement `PanelBackpackSettingsScreen` holds the same server-opened settings menu. Native
categories, ghost slots and templates retain their packet handlers; `layout/backpack/BackpackSettingsLayout` provides
independent category/grid viewports and a template footer. The screen only composes lifecycle and native callbacks:
`SettingsDockViewport` owns the category dock and `SettingsGhostSlots` the ghost grid; both tab hosts (this dock and the
upgrade tab's `BackpackUpgradeViewport`) share `TabControllerViewport` for detached-child movement, clipped drawing and
visibility-scoped input. The dock stacks tabs with their expanded
height, moves closed tabs' detached children too, clips drawing/input/tooltips and scrolls overflow.
Settings ghost slots are classified UPGRADE (direct input only), and the action rail is suppressed.
Escape/native return uses Sophisticated's packet and Tweaks' existing cursor-preserving return.

**Settings return (0.15.7, reworked 0.15.8).** Leaving panel settings (Escape, the Back tab or the open key) makes the server open a native `BackpackContainer` (the client builds a native `BackpackScreen`) before Tweaks reopens the embedded menu. Sophisticated's provider asks for no client-side close, so the settings screen is still current when that screen opens. `SettingsReturnSwap` (decision: pure `SettingsReturnPolicy`) swaps it in `ScreenEvent.Opening` for a `PanelBackpackScreen` over the native menu when the current screen is `PanelBackpackSettingsScreen` and the contents UUID matches, so no native frame draws; Tweaks' embedded menu replaces the stand-in when it arrives. Each decision is logged (`[EvilEye/settings-return]`).

**Ender tab.** 9-column grid at x=112 above the unchanged inventory block; it grows by whole rows, then scrolls (wheel over the grid)
with stable slot indices: scrolled-out slots are moved off the panel so they get no hover, drag or gesture. The locked source slot is
tinted. Geometry is pure `EquipmentStorageLayout`. `PouchOpener.findEnder` picks pouch before bag for the tab icon.

## Panel actions, Trash Can and theme (0.13.0)

**Rail inside the panel.** Tweaks gave no sort/transfer token on its storage menus before 0.13.0, so the rail had nothing to show there. A panel screen that keeps its right edge free publishes a screen-coordinate column through `EquipmentView.setActionArea` (`PanelStorageScreen`, from pure `layout/PanelActionLayout.rail`: right of the grid and scrollbar at `EquipmentStorageLayout.contentRight()`, from the grid top down to above the trash button). `ActionRail` places inside it with `ActionRailLayout.placeInside(area, count, settings, occupied)`; side and offset settings do not apply. Where `actionArea()` is unset (the equipment tab, whose curio grid uses the full width) the rail stays outside on the right. On every screen with an `EquipmentView` the rail drops its trash button.

**Trash as a destination.** `PanelTab.TRASH` (target `trash`) is reachable only from the panel's trash button (`PanelShell` installs `paint/PanelActionButton`; logic in `PanelTrashAction`; bottom-right 18x18 from `PanelActionLayout.trash`). It is never in `PanelTab.strip()`; while it is open no strip tab is selected and `PanelTabState.selectedRect` is null, so the frame's top edge closes. The button shows while the command tree offers `trashcan` and always on the Trash Can. A press requests `trash` through `StorageTabSource` (a pending `PanelTransitions` switch) when Tweaks negotiated it, else runs `/trashcan`; on the Trash Can it returns to the Equipment tab. `EquipmentStorageTweaksBridge.createScreen` maps Kind `trash` to `PanelStorageScreen.trash` (Ender layout: 36 disposal slots, then the player's); `EquipmentInteractionPolicy.Kind.DISPOSAL` slots take direct clicks and are never an automatic gesture target.

**Theme.** `paint/PanelTheme` (panel, border, borderHover, tabIdle, heading, track) is an immutable record: DEFAULT (teal) and TRASH (red), `PanelTheme.of(PanelTab)`. `PanelShell` picks it once per screen (`shell.theme()`) and passes it to the painter, tab buttons, action button and info view. There is no global mutable theme, so the next screen after leaving the trash is teal again.

## Cosmetic armour display

Tweaks sends each player's cosmetic armour and skin mask to negotiated clients; the sink
(`CosmeticArmorTweaksBridge`) stores an immutable display per UUID in `CosmeticArmorState` (cleared on logout).
`PlayerRendererMixin` wraps `render`, `renderRightHand` and `renderLeftHand`; `CosmeticArmorRenderScope`
swaps the player's armour list for the display chosen by `CosmeticArmorRenderPolicy` (skin hides; cosmetic
replaces when shown; else real) and restores it in a `finally`, counting nesting so a hand render inside a body
render cannot restore early. The swap is generic over the armour list, so it works with any armour layer that
reads it. Nothing is written back to the entity.

## Options-time features

`options/defaults` and `options/resourcepacks` act inside `Options.load` (before and after both the full
start-up load and NeoForge's key reload once mods have registered their mappings), inside
`PackRepository.reload`/`rebuildSelected` for the client repository only, and after
`Minecraft.clearResourcePacksOnError`. They read plain files (`config/defaultoptions/`,
`config/evileye_client/resourcepacks.json`) because they run before the mod config is loaded, and they
never write options.txt themselves.

## Recipe-book button

`inventory/recipebook/RecipeBookButton` listens to `ScreenEvent.Init.Post` and removes the vanilla recipe-book
button from crafting screens; the one mixin is an accessor that identifies the button by its sprite set.
The crafting-grid keys and their server protocol were removed in 0.3.2.

## Resources

- `assets/minecraft/atlases/gui.json` adds `evileye_client:tinted_hearts` to the GUI atlas. It reads the
  active packs' `minecraft:hud/heart/*` sprites and emits `evileye_client:heart/<family>/<status>/<rrggbb>/<variant>`
  plus half containers.
- `assets/appleskin/textures/icons.png` and `assets/appleskin/textures/gui/sprites/tooltip_hunger_outline.png`
  keep AppleSkin's paths and layout so resource packs that re-skin AppleSkin (CozyUI+) still apply.
- `assets/evileye_client/textures/gui/effect_widgets.png`, `tiny_numbers.png`: generated, original.

## Integrations

| Mod | Adapter | Gate |
|---|---|---|
| Evil Eye Tweaks | `integration/tweaks/TweaksBridge` | `ModList.isLoaded` before sending inter-mod messages |
| JEI | `integration/jei/ScreenAreasJeiPlugin`, `integration/professions/ProfessionsJeiPlugin` | JEI's `@JeiPlugin` scan |
| EMI | `integration/emi/ScreenAreasEmiPlugin` | EMI's `@EmiEntrypoint` scan |
| Thirst Was Taken | `integration/thirst/*` | `ModList.isLoaded("thirst")` in `ClientBootstrap` |
| Steam 'n' Rails | `integration/railways/NonConflictingKeys`, `railways/mixin/KeyEntryConflictMixin`, `RailwaysMixinGate` | Client-only; the mixin applies only with `railways` loaded. Optional-mod mixin configs (EMI, Sophisticated, Dank, Interstellaris, Railways) share `integration/OptionalClientMixinGate` (client-only plus one required mod id) |


## Inventory actions (0.5.1)

The server publishes sort-v1 descriptors with separate main/storage index lists, bound to a single-use snapshot token. Sort and transfer submissions consume both local tokens to suppress overlap. Source indices are only ordering hints. Input runs at LOWEST priority without cancelled events and is consumed only on submission. Creative survival wrappers use inventory-menu indices, never catalog indices. Catalog mappings refresh when the search collection or connection changes; names and language collation are read per action.


## Owned settings

Every registered Client leaf is discovered recursively through public ModConfigSpec APIs. Defaults and validators stay in the spec; metadata adds names and units. Stored editable values use getRaw(), effective values use get(). Drafts are inert until Apply. Validation precedes every mutation and one spec.save() emits the existing reload event. External updates preserve edited drafts and require explicit conflict resolution.

Tweaks supplies server COMMON catalogs and commits through versioned IMC callbacks using JDK maps. This mod never treats a local sibling TOML as authoritative server data. Each provider has its own revision and outcome; Apply is not a distributed transaction. Disconnect discards remote drafts; pending requests block duplicate submission. A compatible service is optional.

The screen uses GuiGraphics and owned widgets, without Modern UI. Pause placement checks actual widget bounds and rechecks before rendering. If no free rectangle exists, the mod-list config entry remains available. Compact layouts expose a description drawer; the pane scrolls independently. Resource-pack policy and first-install files are outside the editor and are never written.

## Action rail (0.6.1)

inventory/actionrail owns the pure column layout, settings snapshot and screen adapter. The adapter refreshes capabilities and collision bounds before rendering and viewer queries. Both ScreenAreas plugins expose the same actual bounding rectangle. InventorySortInput shares its existing sorting submission with the rail; no server protocol changes. The sidebar keeps operator commands and lends its trash widget to the rail, except on panel screens (`EquipmentView` present), where the panel owns the trash and, where it publishes `actionArea`, the rail is placed inside it by `ActionRailLayout.placeInside` (0.13.0). Effects remain independently configured and are collision reservations. The layout takes a `tabs` input: tab rectangles a screen attaches to its own edges (Sophisticated Core screens, read reflectively by `integration/storage/sophisticated/SophisticatedTabs`) are not child widgets, so the column slides below them instead of overlapping. Effect widgets are never drawn on known storage screens (`hud/effects/StorageScreenPolicy`, fed by `integration/storage/StorageScreens`), beside the panel or in the HUD.

0.7.1 separates menu-lifetime button presence from request readiness. Known sort/transfer controls
remain visually stable during token consumption; each press still rechecks the live bridge. Settings,
cursor/drag safety and collision checks still apply. SortRequestState rejects a consumed token with
no timer-based unlock; a new server snapshot permits another request. Menu or connection replacement
creates a new guard. Failed local submission releases the reservation.

Dank's incremental packets already carry authoritative extended counts. The optional client mixin
changes only the auto-sort argument to DankInventory.setDirty on the Minecraft client thread.
It prevents intermediate client slot writes from moving other slots before their packets arrive.
The integrated server runs on a different thread and retains native auto-sort. No predicted item
moves, replacement payloads or synthetic resync clicks are introduced.

## Stable feedback integration

One `InterModProcessEvent` listener drains Client IMC: `TweaksBridge.process` validates the Tweaks sender,
evaluates each supplier once, then offers the message to each bridge's `accept` (settings, refill, transfer, sort,
equipment) and warns on unknown ones.
TweaksSettingsBridge remains an enqueue producer of `settings_sink_v1`, and an accept-style recipient.

FPS is a self-contained HUD layer with a bounded 60-sample window and pure formatting/position/visibility
policy. Settings use the ordinary discovered local spec and Apply flow. The Interstellaris client-only
Pseudo mixin cancels only `orientation(Entity,float)` for a null entity, returning its existing null sentinel.

Pause layout tries normal candidates then every compact position. The entry is always registered at init,
but inert if no rectangle fits. Bounds changes retry placement. A GUI with no free 20x20 region cannot
safely show another button without moving or covering someone else's controls; it remains logged/inert.

## Transfer click modes

Both transfer buttons pass direction and TransferClick.matching(Screen.hasShiftDown()) to the bridge.
The transfer_request_v2 IMC callback accepts a CompoundTag containing ToPlayer and Matching booleans;
Tweaks owns channel negotiation, tokens and the wire payload. A plain click never falls back to ALL.
Shift-click can use the legacy v1 callback when v2 is unavailable. No inventory mutation is predicted.

## Storage tabs (0.11.0)

`inventory/storagetabs/` adds a Sophisticated Backpack tab and an Ender Pouch tab to the survival inventory and the equipment
panel. Each `StorageTab` holds a `StorageTarget` (find, open) that delegates to a reflective adapter in `integration/storage/`
(`BackpackOpener`, `PouchOpener`): no compile dependency, inert on an API change, and the mod loads without either mod. Opening
repeats the request each mod's own key sends; the mirrored signatures are in `docs/upstream-contracts.md`.

Availability is polled once per client tick from the render pass (`StorageTabs.refresh`), reusing the key's own lookup so a tab shows
exactly when the key would find its target; `StorageTabPolicy` (pure) also hides both while the equipment visibility editor is open.
`StorageTabLayout` (pure) puts the tabs in the equipment panel's own tab strip (`inStrip`, right end; the panel's three tabs are icon-only with tooltips so the strip has room). On the inventory it puts the row above the panel flush right, else below it, else nowhere (`place`), clear of `ScreenObstacles.of` (other
widgets, effects, sidebar) and `ActionRail.areas`. The dependency is one-way: the rail is placed first from `ScreenObstacles`, which
skips `PlacedAfterRail` widgets (the tabs), and the tabs read the rail's areas. EMI and JEI get the row through `ViewerExclusions`.

## Recipe fill (0.14.0)

`integration/emi/mixin/EmiRecipeFillerMixin` injects at the return of EMI's `EmiRecipeFiller.getFirstValidHandler`, the one
place every fill path (the "+" widget, its tooltip and highlight, the craft keybinds) asks for a handler, after EMI chose
its own crafting handler or the JEI bridge's. `CarriedRecipeFillHandler.select` replaces that choice only when the recipe's
backing id (`RecipeFillRecipes`; never a JEMI/generated display id) is owned: `RecipeFillTweaksBridge.batches` asks Tweaks'
preview, which answers -1 unless the open menu is a supported grid on a connection that negotiated `recipe_fill` and the
recipe is an ordinary shaped/shapeless one. The handler keeps the original as delegate:

- `getInventory`: the original's stacks plus Tweaks' carried availability (for highlights and EMI's craftable checks).
- `canCraft`/`craft` for destination `NONE`, routed by `RecipeFillRouting.owned` (since 0.15.2): a positive Tweaks preview
  means Tweaks owns the "+" (`canCraft` needs nothing pending; `craft` sends exactly one request: `Recipe`, `Amount` =
  EMI's amount, `Integer.MAX_VALUE` for Shift; never `StandardRecipeHandler.craft`). A zero-batch preview with an original
  handler and nothing pending is delegated to the original (e.g. DankRecipeTransfer's handler, which Tweaks cannot see
  into), so Dank-only ingredients still fill. A pending request, or no original handler, keeps it with Tweaks. The route is
  re-read at click time, so one click never sends both protocols. Limitation: a Dank supply and a backpack/pouch supply
  are not combined in one fill.
- `CURSOR`/`INVENTORY` destinations go to the original handler with its own inventory.

`inventory/recipefill/RecipeFillRequestState` (pure) holds the one pending request per menu and connection, cleared by the
status, a menu or connection change, or a 2 s timeout, and the last refusal for the tooltip. Status arrives through the
`recipe_fill_status_v1` sink and refusals go to the action bar. `EmiMixinGate` applies the selector with EMI alone and the
JEI-bridge slot mixin only with EMI and JEI. Routing rules are pure in `RecipeFillRouting`.
