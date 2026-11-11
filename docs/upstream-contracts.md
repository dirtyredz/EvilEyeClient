# Upstream contracts

## Embedded backpack settings (0.15.4)

Pinned Backpacks 3.26.20.2244 / Core 1.5.28.2458, inspected locally with javap:
- `BackpackSettingsScreen(SettingsContainerMenu<?>, Inventory, Component)` is subclassable;
  its category factory and item-display provider remain native. Escape calls the protected
  `sendStorageInventoryScreenOpenMessage()`, which sends `BackpackOpenPayload()`.
- `SettingsContainerMenu.ghostSlots` holds authoritative view-only slot indices; `menu.slots` is
  not that grid. Retain native `slotClicked`, `findSlot`, `renderInventorySlots` and overlay methods.
- `IStorageWrapper.getContentsUuid()` supplies transition identity. Replacement also requires
  the exact source screen/connection and a live pending request.
- Host-only settings seams: private `SettingsScreen.updateInventoryScrollPanel()V` is skipped;
  the `render` calls to `StorageSettingsTabControlBase.render(GuiGraphics,int,int,float)` and
  `TemplatePersistanceControl.render(GuiGraphics,int,int,float)` move after the frame. The call to
  `StorageSettingsTabControlBase.renderTooltip(Screen,GuiGraphics,int,int)` is gated by the viewport.
- Accessors: `SettingsScreen.templatePersistanceControl:TemplatePersistanceControl` and
  `SettingsTabBase.openTabDimension:Dimension`, plus the existing detached-child accessor.
- Core-only installations use a marker interface with no Backpacks references in settings mixins.
  Recheck these descriptors in the client transformation audit after either pin changes.

## CozyUI+ v1.11 slot backgrounds (0.10.1)

Read-only inspection of Stable's resource pack `CozyUI+_v1.11_no-fonts.zip` (not a mod jar), SHA-256
`502059e2ab4e9e8ca594e3de0cd69bb54f658b57f10d3dd93640e06f3b2a31b9`.
Its `assets/minecraft/textures/gui/container/inventory.png` is 1024x1024, retaining vanilla's 256x256
logical layout. Slots are baked into this image: rounded group boundaries, alternating shaded columns,
subtle row separators. `assets/minecraft/textures/gui/sprites/container/slot.png` is 18x18 with all
324 pixels transparent. The equipment painter therefore samples a single interior inventory cell
through the game's resource lookup rather than using that sprite or copying pack assets.

## Iron Chests 16.0.7 (0.7.1 investigation)

Read-only bytecode inspection of Stable's `ironchest-1.21-neoforge-16.0.7.jar`, SHA-256
`dae66a38a33c2adac6ca0b7a4fbf4b365ba37a6a1f7a10961028617965c1fcaf`.
No implementation or assets copied. `IronChestScreen` extends `AbstractContainerScreen` and sets
its actual image dimensions. `IronChestMenu` extends `AbstractContainerMenu` directly. Plain tiers
use exact vanilla `Slot`s over one backing container, followed by player slots 9-35 and 0-8:
copper 45 (184x204), iron 54 (184x222), gold 81 (184x276), diamond/crystal/obsidian 108 (238x276).
Their storage slots start at (12,18), spaced by 18, with 9 or 12 columns. Dirt uses `DirtChestSlot`
and must not enter a plain-slot fallback.

Stable's Tweaks 0.9.0 bytecode confirms three barriers: exact vanilla menu classes, exact backing
classes with a 54-slot maximum, and an 81-index bound shared by sort request/state codecs.
The Client rail and bridge have no corresponding menu-class or size restriction. Server support
must change in Tweaks; enabling a Client button cannot authorize a storage transaction.

## Pro Placer 21.1.1 (0.7.0)

Behavior-only inspection of the pinned MPL-2.0 jar `ProPlacer-v21.1.1-1.21.1-NeoForge.jar`, SHA-256
`20ee2f85ca16c7eacca35ff2226fd670c01f5e285c8dd6d304eea5a9bba0c6ac`. No code, wording or assets copied.
Stable rechecked 2026-11-02: reach-around=true, fast-placement=true, bypass-use-block=false,
normal-placement-blocks=[minecraft:scaffolding], key.fast_placement=key.keyboard.unknown.

Observed: reach-around needs MISS, pitch >=45, grounded on-position (otherwise block-position below),
horizontal facing neighbor, and unobstructed outline ray within interaction range. Its face point is
horizontally centered at 75% of collision-shape height; empty-shape fallback uses fractional feet height.
Fast sequences learn direction from two adjacent changed cells. Placement checks the next cell each
tick, preserves fractional hit coordinates, and sets vanilla repeat delay to four while active.
Creative breaking clears destroy delay only when picking the next cell. The toggle initializes from
config at load, lasts for the application session, and reports an overlay message.

Owned differences: exact IDs (no tag/wildcard/negation grammar), block items only, scaffolding always
ordinary, and cleanup on invalid/rejected targets, item/components, screen/world/config changes.
Pure geometry/sequence tests and dedicated-server obstruction/blocked-use tests cover decisions;
manual client acceptance remains necessary. No server changes.

Behaviour was studied from the exact jars the Evil Eye NeoForge pack pinned (migration cache
`artifacts/evil-eye-pack/migration/neoforge-1.21.1/cache/mods/`), decompiled for behaviour only, and
from the pack's config files. No code, translations or textures were copied; this mod is an independent
implementation under MIT. Study notes: `artifacts/minecraft-mods/jobs/2026-11-01-evileye-client/`.

| Jar | SHA-256 | Licence |
|---|---|---|
| `yeetusexperimentus-neoforge-87.0.0.jar` (CurseForge 635427 / 5444189) | `9117db8b5905abf18f64fdf8f8d8ca5a91c23abd0a7fa2c9986c21aa17d74e75` | All Rights Reserved |
| `PickUpNotifier-v21.1.1-1.21.1-NeoForge.jar` (351441 / 6409785) | `b49535698de9c7b5a879c8ec99175771d87d5261d5cc4c6152ba1fa51fc5676a` | MPL-2.0 |
| `StylishEffects-v21.1.3-1.21.1-NeoForge.jar` (543661 / 8319771) | `ee312720bf882c688f15b156d33b2194faf8b5e1b94ba112b2c841ac1d9f0501` | MPL-2.0 |
| `colorfulhearts-neoforge-1.21.1-10.5.9.jar` (854213 / 6830399) | `332a7f3df1274cabeae05e9361c41561c42a670787adc7e4b6795961b4721401` | MIT |
| `enchdesc-neoforge-1.21.1-21.1.11.jar` (250419 / 8693034) | `868d3eab3305d96dd3ecf510d18a7aa7444e2aea168695cf4aff23a96bec975f` | LGPL-2.1 |
| `appleskin-neoforge-mc1.21-3.0.9.jar` (248787 / 7854442) | `38b48dd6231341c9f964ce6e42c57ec866c6cc8f72bec938390a59bafb3922df` | The Unlicense |
| `bookshelf-neoforge-1.21.1-21.1.81.jar` (228525 / 7606240), library | `19e88d40da2b6a114c2b808f7fb469d96e66a5379df0a8a43fcb7834498b3e76` | LGPL-2.1; only Enchantment Descriptions used it |
| `ThirstWasTaken-1.21.1-2.1.5.jar` (kept; integration target) | — | MIT |
| `BetterAdvancements-NeoForge-1.21.1-0.4.3.21.jar` (CurseForge 272515 / 5850587) | `60b548bef04a2f0e1da686ee9035c2e3d4ed0459a17d7a4836fc26af6de6b60e` | "Don't Be a Jerk" non-commercial |
| `Controlling-neoforge-1.21.1-19.0.5.jar` (Modrinth xv94TkTM / FaNppCJJ) | `cc525fb6b030d9e4d33176983f278919e17b33935e2ca568929bdfa98f2b44a0` | MIT |
| `Searchables-neoforge-1.21.1-1.0.2.jar`, library | `ca193f0c69033d8f709f9e073a7c1ef4ea46714e5c2f94eb23ace12781c6aa68` | MIT; only Controlling used it |
| `defaultoptions-neoforge-1.21.1-21.1.8.jar` | `d12790dc1f0857778d282c00ad5be56882ac6fce44769c1f012be09b5604874a` | All Rights Reserved (not decompiled) |
| `ResourcePackOverrides-v21.1.0-1.21.1-NeoForge.jar` | `5aab7282d287a7de64d6be4e20f4c3b9c577add436ac89fd643b6ce9b4445738` | MPL-2.0 |
| `JustEnoughProfessions-neoforge-1.21.1-4.0.5.jar` | `b320b47f1791f56df9e1a05138f0e312e6e54541945ff15f2f1fd398cd1d4d9d` | MIT |
| `MouseTweaks-neoforge-mc1.21-2.26.1.jar` (CurseForge 60089 / 5637846) | `68e6f4201c5de97b77929a7215c9552495696ca6a3bf3ae4eacc34e135f6cc8b` | BSD-3-Clause |
| `craftingtweaks-neoforge-1.21.1-21.1.11.jar` (client half; server half in Evil Eye Tweaks) | `0964fefc4a07120a53232b2d934fac4baf15fdaa99b69add30a18a642bc1cf98` | All Rights Reserved (not decompiled) |
| `balm-neoforge-1.21.1-21.0.66.jar`, library | `6be660e1f6d169553bf44f66d4f78bb9e96a1d66ce108d9608819e3ce6bfba34` | All Rights Reserved; only Crafting Tweaks and Default Options used it |

Pack configs read: `config/stylisheffects-client.toml`, `config/colorfulhearts.toml`,
`config/appleskin-client.toml`, `config/enchdesc.json` (an older key format the 1.21.1 jar ignores, so
its defaults applied), `config/resourcepackoverrides.json` (New Hearts, CozyUI+). No Pick Up Notifier or
Yeetus config is tracked: defaults applied.

## Yeetus Experimentus 87.0.0

Observed: client mixins forcing `CreateWorldScreen.tryApplyNewDataPacks`'s confirm flag false, the
lifecycle passed to `WorldOpenFlows.confirmWorldCreation` to `Lifecycle.stable()`, the second boolean
local of `openWorldCheckWorldStemCompatibility` false, and `PrimaryLevelData.hasConfirmedExperimentalWarning`
true. Ours: same prompts skipped, but through `confirmWorldCreation`'s own `skipWarnings` argument and
without touching `PrimaryLevelData`, so the world's lifecycle and NeoForge's saved flag are untouched.

## Pick Up Notifier 21.1.1

Observed defaults: items, experience and arrows on; experience shows value; creative logging on;
`EXCLUDE_NAMED` merging (same item, hover name and rarity); display 80 ticks, move 20, fade on; sprites
on; white text, rarity colours; bottom right, offsets 8/4, half the screen height, scale 4 (of 6, i.e. 0.67 of the GUI scale; Evil Eye Client 0.3.1 defaults to 1.5);
amount as text "x3" (mirrored "3x" on the right), single counts shown, no inventory total, no backdrop.
Client: take-packet mixin after the thread hop; transparent sprites through an off-screen target.
Server (NeoForge): `ItemEntityPickupEvent.Pre` at HIGH copies the stack, at LOW either sends a stack
receipt for what a backpack took (`canPickup != DEFAULT`) or predicts a partial pick-up from free
slots and marks the entity handled. Collector: `ArrayList` with linear duplicate search and
front removal; per-frame stream averages.

Ours: same display contract and defaults. Partial pick-ups come from the take packet (NeoForge reports
the real amount) instead of the prediction; Tweaks' receipt covers only the absorbed part whatever the
`canPickup` result, so there is no handled-entity set. Indexed `LinkedHashMap` log. Not ported:
per-dimension blacklist files (none in the pack), `force_client_only`, the reload command.

## Stylish Effects 21.1.3

Observed (pack config): GUI_COMPACT widgets for HUD (right edge, offsets 3/3, alpha 0.85, respects
hidden particles, no fallback) and screens (right of the menu, border 3, alpha 1.0, ignores hidden
particles, fallback on, effects everywhere, blacklist `curios:curios_container`, `tconstruct:*`,
`mekanism:*`, hover tooltips with duration); five columns, 255 rows, gaps 1, scale 4; compact style
white amplifier top-left, grey duration, blinking, ambient cyan border, no quality border, no separate
rows. Grid rules: columns from available width, rows squeezed when they overflow, top offset 1;
durations "m:ss"/"h:mm:ss", ∞ at 72000+ ticks; blink formula in the last 200 ticks. Renderers rebuilt
every client tick and effects re-sorted every frame; JEI handler disabling JEI's own effect area.

Ours: same layout rules and look with original textures; arrangement cached by signature. Not ported:
INVENTORY_COMPACT / INVENTORY_FULL_SIZE, menu debug chat, the public widget API events, REI support (REI
not in the pack). Added: an EMI exclusion area.

## Colorful Hearts 10.5.9

Observed (pack config = defaults): health palette vanilla + 10 colours, status single colours
(poisoned `#739B00`, withered `#0F0F0F`, frozen `#3E70E6`); absorption palette vanilla + 10 colours,
status pairs. Stacking: visible row = next colour over the row below; absorption after health hearts
(`maxAbsorbing` 20, or `40 - max - max % 2` below 19 max health); half containers for odd maxima.
Coloured sprites generated by an atlas source from its own grey base textures. Health layer replaced at
`RenderGuiLayerEvent.Pre` LOWEST with its own blink/regen/shake. AppleSkin compat: cancels AppleSkin's
health preview and draws coloured preview hearts. Tab list hearts coloured by mixin.

Ours: same stacking and palettes, tints derived from the active pack's own sprites (New Hearts), status
priority poison > wither > freezing (vanilla's; upstream picked from a hash map). Coloured food preview
built in. Not ported: tab list hearts, in-game colour editor, heart API events.

## Enchantment Descriptions 21.1.11

Observed: descriptions after each enchantment line via `ItemEnchantments.addToTooltip` mixins with
local capture; keys `enchantment.<ns>.<path>.{desc,description,info}[.<level>]`, then the
enchantment's own description key with the same suffixes; dark grey; options books-only,
enchanting-table-only, Shift-to-show with hint. Translations bundled for vanilla and some other mods.

Ours: same key convention and options; insertion by wrapping `Enchantment.getFullname` and the
following `Consumer.accept` (no local capture); keys cached per enchantment and level until reload.
Original English text for vanilla and the two pack enchantments without their own (Farmer's Delight
Backstabbing, Ars Elemental Soulbound); 63 other pack enchantments ship their own `.desc` keys.

## AppleSkin 3.0.9

Observed: server sync of saturation (any change) and exhaustion (≥ 0.01) per living tick, written into
client food data; layers `health_offset`, `food_offset`, `health_restored`, `hunger_restored`,
`saturation_level`, `exhaustion_level` around the vanilla layers; held food preview (main, then off
hand) with a flash cycle; estimated-health formula; tooltip shanks and saturation gems; F3 line;
textures `appleskin:textures/icons.png` and sprite `appleskin:tooltip_hunger_outline`. Per-player maps
never cleared on logout.

Ours: same overlays, formula and settings. Server sync lives in Evil Eye Tweaks, sent only on change
and only to clients that negotiated it, kept per player object (cleared on logout/respawn); client
food data is not written. Fallback without Tweaks: vanilla saturation, exhaustion hidden. Not ported:
the `FoodValuesEvent`/`HUDOverlayEvent`/`TooltipOverlayEvent` API (no consumer in the pack except
Thirst, handled directly).

## Wave 3 (0.2.0)

Study notes and decompiled open-licence sources: `artifacts/evil-eye-pack/jobs/2026-11-01-evileye-wave3/study/`.
The two All Rights Reserved jars were not decompiled: their behaviour comes from their configs, language
files, class names (no code) and the keys and packs saved in the pack's instances.

- **Better Advancements 0.4.3.21.** Pack values from `config/betteradvancements-client.toml`. The 1.21.1 jar
  has no `colorWholeCriteriaText` or `criteriaRotationSpeed` (the pack file came from the 1.20 build); ours
  keeps both: whole-criterion colouring off, and paging of criteria lists taller than the screen every 66
  ticks at speed 3 (upstream draws a long list past the screen edge). Criteria detail values are upper case
  (`DEFAULT`, not `Default`).
- **Controlling 19.0.5 / Searchables 1.0.2.** Observed: subclass of `KeyBindsScreen` with a search box
  (Searchables' field syntax and autocomplete), All/None/Conflicting display modes, None/A-Z/Z-A sort, a
  free-keys list and confirm-to-reset. Ours: same screen shape over vanilla entries; `name:`/`category:`/
  `key:` terms instead of Searchables' grammar, no autocomplete.
- **Mouse Tweaks 2.26.1.** `config/MouseTweaks.cfg`: RMB 1, LMB with item 1, LMB without item 1, wheel 1,
  search order 1 (last to first), direction 0 (normal), scaling 0 (proportional). Same gestures through
  `slotClicked`; its `IMTModGuiContainer3Ex` API and opt-out annotations are not provided (no pack mod uses
  them).
- **Just Enough Professions 4.0.5.** Observed: JEI category per profession with job-site POI blocks, villager
  render, emerald and spawn-egg catalysts. Ours: same, without per-mod item swaps or the custom background.
- **Default Options 21.1.8 (ARR).** Observed from behaviour and files: `config/defaultoptions/keybindings.txt`
  sets keys missing from options.txt and becomes their default; `options.txt`/`servers.dat` defaults for
  fresh instances; a difficulty default (the pack's generated `defaultoptions-common.toml` left NORMAL, the
  vanilla default). Ours: keys, options.txt and servers.dat; difficulty and the save command not ported.
- **Resource Pack Overrides 21.1.0.** Observed: schema-2 `default_packs` on an empty selection,
  incompatible defaults kept, `required`/`force_compatible`/`fixed_position`/`default_position`/`hidden`/
  `title`/`description` overrides, groups, failed-reload fallback (5 per session), vanilla pack kept lowest.
  Ours: all but `hidden`, `title` and `description` (unused). Policy file renamed to
  `config/evileye_client/resourcepacks.json`.
- **Crafting Tweaks 21.1.11 (ARR), client half.** Pack values from `config/craftingtweaks-common.toml`
  [client]: mode HOTKEYS, right-click crafts stack, hide the vanilla crafting guide. Key defaults from the
  instances' saved options (K, Ctrl+K, Shift+K compress; Tab, Ctrl+Tab refill; others unbound). The key
  names became `key.evileye_client.crafting.*`; saved `key.craftingtweaks.*` values were imported once.
  Removed in 0.3.2 except the hidden recipe-book button (see DECISIONS).

## Wave 5 (0.3.0)

- **FTB Library 2101.1.39 (ARR) sidebar.** Observed from its `assets/ftblibrary/sidebar_buttons/*.json`, its
  language file and the pack's `ftblibrary-client.snbt` (no code read): `toggle/gamemode` (`/ftblibrary
  gamemode`, survival/creative), `toggle/day`, `toggle/night`, `toggle/rain` (all `requires_op`), FTB
  Essentials' `trash_can` (`/trashcan`, needs the server mod) and a config button; position `top_left`, grid
  gamemode/day/night/rain on row 0, trash can and config on row 1. Ours: same buttons and order through
  vanilla commands, visibility from the command tree; no config button, edit mode or custom icons.

## Equipment panel (0.4.0)

Behaviour-only study; no code, text or art copied. Study notes: `artifacts/minecraft-mods/jobs/2026-11-01-equipment-screen-plan/`.

| Jar | SHA-256 | Licence |
|---|---|---|
| `cosmeticarmorreworked-1.21.1-v1-neoforge.jar` (CurseForge 237307 / 5610814) | `6328049755735159c55f5918ac301cff53a8d8790c3fe63e32e7d8a0e37f123f` | not recorded; studied for behaviour only |
| `curios-neoforge-9.5.1+1.21.1.jar` | not recorded | not recorded (compile dependency of Tweaks only, not of this mod) |

- **Cosmetic Armor Reworked (CAR).** Observed: four cosmetic slots (storage 0/1/2/3 = feet/legs/chest/head),
  one item per slot and `ItemStack.canEquip`, per-slot skin flags, a local display-disable switch, its own
  `RecipeBookMenu` that replaces the current menu, uncompressed `playerdata/<uuid>.cosarmor`
  (`Size`, `Items`, `Hidden`; the pack's files carry `Size` 11). Appearance rule: skin flag hides, else a non-empty
  cosmetic replaces, else real armour. Ours: same rule in `CosmeticArmorRenderPolicy`; storage, menu and sync
  live in Evil Eye Tweaks and the file is converted by Evil Eye World Migration. Not ported: `/coshat`,
  `/clearcosarmor`, the hidden-flags payloads (dormant in this jar).
- **Curios 9.5.1 surfaces this mod touches (by string, `@Pseudo`).** `top.theillusivec4.curios.client.ClientEventHandler.onClientTick`
  (its `PacketDistributor.sendToServer` call is wrapped), and `top.theillusivec4.curios.client.gui.CuriosButton`
  (`lambda$new$0`, the button's press handler, at `HEAD`). The key mapping `key.curios.open.desc` is read to close
  the panel on the same key. No Curios type is referenced in code. Re-check these three names after a Curios bump.

## IPN round-2 subset

Historical 0.5.0 subset (superseded by the round-4 section below): the approved sorting comparator remained unimplemented; no sorting parity claim is made. Move-all follows merge-first, main-inventory-only behavior and original geometry. Consumption matches all components; identical-tool matching omits damage only. The owner amendment adds offhand and tagged same-kind tools. The pack retains its IPN/libIPN pins for sorting. No upstream implementation, translations or assets were copied.

## Inventory actions (0.5.1)

Round-4 sorting follows DEFAULT/SEARCH_TAB: localized custom name (blank last), first item-identity search rank (missing -1), tooltip-ordered enchantments, damage, localized display name, ordered potion effects, then supported component values and stable ties. Inspected IPN 2.2.5 component behavior includes sorted shared keys, map size, typed NBT, text contents/siblings, map/dyed values, projectiles, enchantment score and potion score. No upstream implementation, translations or assets copied. Dank Storage 20 (CurseMaven 335673/7539725) exposes the bulk setItemsDank/setDirty(false) seam.


## Settings visual reference (2026-11-02)

ModernUI-NeoForge-1.21.1-3.13.0.1-universal.jar declares LGPL-3.0-or-later. The approved reference notes describe rounded panels, an icon rail, tabs and restrained accents. The settings screen is an independent GuiGraphics implementation: no Modern UI code, translations, fonts or assets were copied, and no Modern UI dependency was added. Removing Modern UI in wave 6 does not require this screen to be rewritten.

## Storage tabs (0.11.0)

Read-only inspection of the Stable cache jars (2026-11-05). Mirrored by reflection in `integration/storage/`:

- Sophisticated Backpacks 3.26.20: key (no GUI) sends `new BackpackOpenPayload()` via `PacketDistributor.sendToServer`; the server
  opens the first backpack from `PlayerInventoryProvider.runOnBackpacks` (inventory, offhand, armour, Curios). Client lookup:
  `PlayerInventoryProvider.get().findBackpack(Player, BackpackInventorySlotConsumer)` (`accept(ItemStack, String, String, int)`).
- EnderChests 1.0 + Shetiphian Core 1.1: `EventHandlerClient.openCarriedBag(IOpenable.Type.POUCH)` = `EnderChests.CURIO_SCANNER`
  (`BiFunction<LivingEntity, Type, Pair<String, ItemStack>>`, location `curio|<id>|<index>`), else `Inventory.items` from the last slot
  with `Type.test(ItemStack)`; then `IOpenable.openInventory(ItemStack, Player)` on the client and
  `Services.NETWORK.sendToServer(new PacketOpenBag(location, Type))` (location `inventory|<i>` for the scan).

## Embedded storage tabs (0.12.0)

Sophisticated Backpacks 3.26.20.2244 + Sophisticated Core 1.5.28.2458 (compile-only, loader-gated) that `EmbeddedBackpackScreens` depends on:
- `StorageContainerMenuBase.isStorageInventorySlot(int)` to tell storage slots from player slots.
- `getUpgradeSettingsControl().getTabRectangles()` (the existing `SophisticatedTabs` read) for the action rail and exclusion
  areas on native screens.

Backpack tab host (0.15.0, `PanelBackpackScreen extends StorageScreenBase<BackpackContainer>`), inspected in the pinned jars:
- Constructor: `StorageScreenBase(S, Inventory, Component)` calls the private `updateDimensionsAndSlotPositions(int)`, which
  calls the protected `updateStorageSlotsPositions`, `updatePlayerSlotsPositions`, `updateExtraSlotsPositions` and
  `updateUpgradeSlotsPositions` (overridden; no-ops before `init`) and resets `imageWidth`/`imageHeight`/
  `inventoryLabelX/Y`. The same private method runs from `resize` and from the upgrade-change listener set in `init`;
  `render` re-runs the storage, player and extra hooks after `detectSettingsChangeAndReload()`.
- Protected overrides: `shouldShowSortButtons()` false, `addSearchBox()` no-op, `getStorageSettingsTabTooltip()`,
  `renderBg`, `renderLabels` (the native storage and upgrade slot draws live there); public `getUpgradeSlotsRectangle()`
  empty.
- Mixin `StorageScreenBaseMixin` (HEAD cancel, host only): `addTransferButtons()V`, `updateInventoryScrollPanel()V`,
  `initUpgradeInventoryControls()V`; `@WrapWithCondition` on `render`'s call
  `UpgradeSettingsTabControl.render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V`.
- Accessors: `StorageScreenBase.upgradeSwitches` (`Set<ToggleButton<Boolean>>`, built at x = left - 22,
  y = top + 8 + 16 * slot; the dock maps each by that position), `modalOverlay`, invoker
  `renderUpgradeSlots(GuiGraphics,int,int)`; `SettingsTabBase.hideableChildren`, invoker `onTabIconClicked(int)`;
  `UpgradeSettingsTab` invokers `getContainer()` and `moveSlotsToTab()`.
- Public API used: `UpgradeSettingsTabControl` children (`StorageSettingsTab` first, then one tab per
  `getUpgradeContainers()` entry), `getOpenTab()`, `SettingsTabBase.close()`, `WidgetBase.setVisible` (a hidden widget is
  neither drawn nor hovered nor clicked), `CompositeWidgetBase.setPosition` (moves current children only),
  `renderInventorySlots(GuiGraphics,int,int,boolean)`, `isTextBoxFocused()`, menu `upgradeSlots`, `getFirstUpgradeSlot`,
  `getNumberOfUpgradeSlots`, `getTotalSlotsNumber`, `openSettings`, `UpgradeContainerBase.getSlots`, `GuiHelper.ICONS`
  (settings icon, UV 16,96).
- Audit: `tools/testing/client_mixin/run.cjs` in the pack, with `defaultRequire: 1`; re-check every descriptor above after
  any Sophisticated Core bump. Tweaks' `EmbeddedBackpackUpgradeGameTests` (storage contract tests) pin the server side.

Trash and rail tokens (0.13.0, Evil Eye Tweaks 0.13.0): the `equipment_storage` menu now carries sort/transfer tokens, which lets the action rail work on the panel's storage tabs (on backpacks Tweaks runs Sophisticated's own sort server-side), and it serves Kind `trash` (36 disposal slots, then the player's) for `StorageTabSource.request("trash")`. When Tweaks did not negotiate the `trash` target, `PanelTrashAction` runs `/trashcan` (Evil Eye Essentials, gated by the command tree) and the old standalone screen opens. With Tweaks 0.12.x the panel's menus give the rail no actions.

EnderChests 1.0: `EnderChests.CURIO_SCANNER` and `IOpenable.Type` BAG / POUCH, used by `PouchOpener.findEnder` (pouch first, else bag) for the tab icon; the storage itself is served by Tweaks' menu.

## EMI 1.1.24 recipe fill surfaces (0.14.0)

- `EmiRecipeFiller.getFirstValidHandler(EmiRecipe, AbstractContainerScreen)` (static, `dev.emi.emi.registry`): handlers by
  menu type (`InventoryMenu` keyed null), first `supportsRecipe` wins, then `extraHandlers` (the JEI bridge) when none or a
  coerced handler on a non-inventory screen. Used by `RecipeFillButtonWidget` (constructor: `canCraft`, `getTooltip`) and
  `performFill`. Mixin target of `EmiRecipeFillerMixin` (RETURN, remap=false).
- `RecipeFillButtonWidget.mouseClicked`: `performFill(recipe, screen, FILL_BUTTON, NONE, Shift ? Integer.MAX_VALUE : 1)`;
  `performFill` builds `EmiCraftContext(screen, handler.getInventory(screen), type, destination, amount)`, calls
  `canCraft` then `craft`, and on true re-opens the screen.
- `EmiRecipe.getBackingRecipe()` (default `EmiPort.getRecipe(getId())`); JEMI crafting recipes are `EmiCraftingRecipe`s with
  the JEI registry name as id, category `VanillaEmiRecipeCategories.CRAFTING`.
- `StandardRecipeHandler.renderMissing(recipe, inventory, widgets, draw)` (static, `@Internal`) for the highlight;
  `EmiPlayerInventory(List<EmiStack>)` and its public `inventory` map.

## Steam 'n' Rails 0.3.0-beta.2 Controls-screen conflicts (0.15.10)

- `com.railwayteam.railways.registry.CRKeys.NON_CONFLICTING_KEYMAPPINGS`: `public static final Set<KeyMapping>`, read by reflection (`NonConflictingKeys`).
- Vanilla/NeoForge 21.1.265: `KeyBindsList$KeyEntry.refreshEntry` calls `KeyMapping.same(KeyMapping)` once, as `this.key.same(other)`; `KeyEntryConflictMixin` wraps it. The `keymapping.hasKeyModifierConflict(key)` branch (modifier-key vs bound key) is deliberately untouched.
- Audit: pack `tools/testing/client_mixin/run.cjs` must show `KeyEntryConflictMixin` applied; Railways' own stale mixin still reports as a missing target (allow-listed in the pack).
