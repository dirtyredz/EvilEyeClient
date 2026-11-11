# Decisions

## 2026-11-11 - Client 0.15.10 carries Railways' Controls-screen conflict fix

Railways 0.3.0-beta.2 never applies its `KeyBindsList$KeyEntry` wrap because the class moved in 1.21. We re-implement the behaviour (not the code) in a client mixin gated on `railways`, reading its exempt key set by reflection so there is no compile dependency and an absent or changed Railways means vanilla behaviour. **Rejected:** repacking the Railways jar; waiting for upstream; a Railways compile dependency.

## 2026-11-09 - Client 0.15.6 contiguous Backpack dock and visible settings

The dock shows the settings button, then all upgrade slots as one column with switch and launcher beside each slot. The launcher shrank from an 18 px button to a 6x6 chevron because the panel has only 25 px between the scrollbar and the action rail. The settings screen keeps the storage tabs' vertical margin and draws its category tabs in front of the frame. **Rejected:** widening the panel (shared 340 px width, 363 px screens), a launcher column (no room beside the rail), showing the inventory in settings (the menu has no player slots).

## 2026-11-09 - Client 0.15.5 clamps the storage panel above the HUD hotbar

`EquipmentStorageLayout` sized the panel to the screen less 4 px, centred, so on tall windows its hotbar row sat under the vanilla hotbar and EMI's bottom bar. The height now leaves `VERTICAL_MARGIN` (28 GUI px) above and below (symmetric because vanilla centres the screen); extra rows scroll. Below the point where the 236 px minimum panel needs the room the margin shrinks to as little as 4 px. Rejected: moving `topPos` up to dodge only the bottom (fights the vanilla/Sophisticated centring and hides the tab strip).

## 2026-11-09 - Client 0.15.4 embeds the real backpack settings menu

Resolves the settings deferral below. `PanelBackpackSettingsScreen` subclasses the pinned native
`BackpackSettingsScreen`, retaining category factories, ghost-slot click/overlay behavior, templates,
preview provider and return packet. The settings dock stacks the native tabs vertically; its viewport
and the ghost grid scroll independently. Templates occupy a bottom band. Upgrade installation
controls belong to the storage menu and return with it.

Only a dock click from the exact `PanelBackpackScreen` arms replacement: source screen identity,
connection identity, backpack contents UUID and a 40-tick deadline must match the arriving settings
menu. Any intervening screen, mismatched menu or logout clears the request. Duplicate clicks are
ignored while pending. Tweaks' existing `BackpackSettingsReturn` owns the server return and cursor.
No new payload or Tweaks change is needed. Native settings opened outside the panel stay native.

Scoped Core seams skip native grid scrolling and pre-frame control drawing, and clip category
tooltips. Protected overrides own geometry and labels. Tradeoff: pinned private API coupling, as
with the storage host; client transformation and visual acceptance remain in the owner/pipeline gate.

## 2026-11-09 - Client 0.15.3 full-height vertical Backpack dock

Supersedes the 0.15.0 dock geometry and the earlier bottom-left request in dk-e9886624:
the current owner brief asks for one full-height column. Keep it between the storage scrollbar
and the action rail, so inventory positions and the player model stay intact. Stack each installation
slot, native enable switch and launcher vertically. Reserve paging controls before computing capacity;
more upgrades remain reachable by arrows and wheel, and resize clamps the page. Paint separate slot
frames from the same rectangles used for slot placement; a contiguous grid would paint over controls.

In-panel settings (dk-c0b7b6e5) remain open. Inspection of pinned upstream bytecode confirms
BackpackContainer.openSettings sends a server action, and the server opens a different menu.
SettingsScreen requires SettingsContainerMenu (ghost slots and settings-category containers);
StorageSettingsTabControlBase requires that SettingsScreen. Our embedded factory accepts only
BackpackContainer. Reusing those widgets with the current menu is unsafe: slot indices and packets
would target the storage menu. A follow-up needs a panel host for the real settings menu and reliable
identification of the embedded settings transition, preserving cursor/return handling. The existing
native settings round trip remains functional; this patch does not claim embedded settings support.

## 2026-11-08 - Client 0.15.2 recipe fill: empty Tweaks preview is delegated to the original handler

Amends the 0.14.0 entry below ("Tweaks owns the transfer", "never falls back").
- **Routing (`RecipeFillRouting.owned`).** A positive Tweaks preview: Tweaks owns the "+". A zero-batch preview with an
  original handler and nothing pending: delegated to the original (e.g. DankRecipeTransfer's handler). A pending request,
  or no original handler: Tweaks. The route is re-checked at click time and one click never sends both protocols.
- **Why.** Tweaks cannot see Dank storage, so it previews 0 batches for Dank-only ingredients and the "+" did nothing.
- **Limitation.** A Dank supply and a backpack/pouch supply are not combined in one fill. Rejected: sending both
  protocols (double transfer risk).

## 2026-11-07 - Client 0.15.0 Backpack tab upgrade dock: a real StorageScreenBase host

Supersedes the 0.12.1/0.13.0 decisions only for upgrade slots, upgrade tabs and settings; native search and sort stay off
the panel (the panel's action rail sorts and transfers).
- **Owner requirement: Sophisticated's side controls in the empty space right of the player inventory, inside the frame.**
  The dock holds the settings button, then one row per upgrade slot (enable switch, the slot, the tab launcher), three
  rows a page with arrows left of the trash button. The rail keeps the right edge above the dock and hides rather than
  move outside when there is no room (`EquipmentView.setActionArea(area, true)`).
- **The host is a real `StorageScreenBase`, not a `BackpackScreen` subclass and not a hidden second screen.** The upgrade
  tab factories (`UpgradeGuiManager.getTab`, `UpgradeSettingsTabControl`) need the screen they draw in; reusing them keeps
  every registered upgrade UI, its packets, enable switches and rejection feedback Sophisticated's own. Rejected:
  reimplementing upgrade UIs (dozens, each with server contracts); patching `BackpackScreen` geometry again (0.12.0 failed:
  private sizing and tabs attached to its own edges).
- **Geometry through Sophisticated's protected hooks; four scoped seams for the rest.** The slot-placement hooks, search and
  sort are protected overrides. A mixin skips, for the host only: transfer buttons, the storage scroll panel, the
  inventory-column controls (tank/battery columns), and the controller's draw before the frame (the host draws it after).
  Accessors move the native switches and tabs. Tradeoff: coupling to pinned Core internals, guarded by
  `defaultRequire: 1`, the pack's client transformation audit and `docs/upstream-contracts.md`.
- **Upgrade tabs open inward.** All native tabs share one origin top-left inside the frame; only the open one is visible.
  It covers the player model first and the storage grid when wider, never the dock; covered storage/player slots leave the
  panel until it closes; a tab taller than the frame scrolls (wheel) and only wholly visible slots stay reachable. Escape
  closes the tab before the panel. Rejected: opening outward like native tabs (outside the frame).
- **Settings use the existing round trip** (`menu.openSettings()`; Tweaks' `BackpackSettingsReturn` reopens this tab with
  the cursor); no new protocol. Tweaks stays 0.14.0 (test-only additions).
- Known gap: tank and battery inventory columns (and the mob-catcher storage overlay) are not drawn on the panel; their
  tabs work.

## 2026-11-07 - Client 0.14.0 recipe fill: scoped EMI selector hook, Tweaks owns the transfer

- **Hook the handler selection, not registration.** EMI picks the first registered handler for a menu type (its own
  crafting handlers register first) and consults the JEI bridge only after; adding another handler cannot take precedence.
  A RETURN inject on `EmiRecipeFiller.getFirstValidHandler` covers EMI and JEI-through-EMI recipes in one place and only
  replaces owned recipe/menu pairs. Rejected: a standalone JEI transfer handler (JEI is not the pack's viewer; would
  compete with the bridge), extending `StandardRecipeHandler` (its `craft` moves items client-side or via EMI's packet).
- **Ownership comes from Tweaks' preview, not the token.** A spent or pending token refuses; it never falls back to EMI's
  native fill, so one click is one transfer.
- **Backing ids only.** JEMI and generated recipes can carry synthetic ids; the request names `getBackingRecipe().id()`.
- **Viewer variant choice is not sent.** Tweaks keeps the grid's variant, else the most plentiful; the request has no items.
- **Cursor/inventory crafting keeps EMI's handler.** Only the "+" (destination `NONE`) is owned.
- Needs Evil Eye Tweaks 0.14.0; with older Tweaks nothing changes.

## 2026-11-07 - Client 0.13.0 panel rail, Trash Can and scrolling info

- **The action rail sits inside the panel; Sophisticated's native controls are not restored (owner amendment).** The rail was missing on the Backpack/Ender tabs only because Tweaks gave no sort/transfer token there (fixed server-side in Tweaks 0.13.0). Rather than bring back Sophisticated's search/sort/upgrade/settings controls (rejected: they drew outside the frame in 0.12.0), our own rail provides sort and transfer, placed in a column the screen publishes (`EquipmentView.actionArea`). Screens without a free right edge (equipment) keep the outside rail. Side/offset settings do not apply inside.
- **Trash is a destination, not a tab.** The panel's corner button opens it, so the strip holds only tabs the player chose; it appears in no strip, selects no tab and closes the frame's top edge. Rejected: a permanent strip tab (a disposal tab invites accidents and still needs the command-tree gate). With older Tweaks the button runs `/trashcan` instead.
- **The theme is an immutable per-screen record.** `PanelTheme` DEFAULT/TRASH is chosen once by `PanelShell` and passed down; rejected: a global current theme, which would leak red into the next screen. `EquipmentPanelStyle` was removed.
- **Attributes & Effects scroll instead of paging.** Paging hid rows behind buttons and a shorter column stuck on its last page; independent per-column scrolling with a scrollbar shows the same rows with less state (`EquipmentInfoLayout` is pure viewport math). Curio paging is unchanged.
- Needs Evil Eye Tweaks 0.13.0 for the panel trash and the in-panel rail; older Tweaks keeps `/trashcan` and a rail with no actions on the panel's menus.

## 2026-11-05 - Client 0.12.0 embedded storage tabs and the inventory key

Backpack and Ender tabs now open inside the equipment panel instead of Sophisticated's or EnderChests' own screens. Choices:
- **E opens the panel (survival only).** Owner ruling: the panel replaces `InventoryScreen` for the inventory key. Creative keeps its own screen (no clean way to replace it without breaking its tabs); spectator, a disabled panel, a missing channel or a window too small stay vanilla. If no panel screen opens within 10 ticks, vanilla opens once, so a stalled server never costs the inventory. Rejected: a new keybind (E would still open vanilla).
- **The embedded backpack is laid out by this mod, like the Ender tab (revised 0.12.1; 0.12.0 subclassed Sophisticated's `BackpackScreen`, option B).** The subclass drew the native upgrade tabs, buttons and slot geometry outside the panel and could not be made to line up with the frame. `PanelStorageScreen` now shows the backpack's storage and the player's inventory in the panel (`StorageSlots` classifies the menu's slots); upgrade slots and native controls (search, sort, upgrade UIs) are not offered. Cost: compile-only Sophisticated Backpacks dependency for `BackpackContainer.isStorageInventorySlot`, no private-method reflection. Rejected: keeping the subclass and patching its geometry (private sizing, tabs attached to its own edges).
- **The strip is placed by visible index.** Hidden Backpack/Ender tabs leave no gap; `EquipmentStrip.tab(visibleIndex, selected)` replaces ordinal placement, and the storage tabs are strip tabs, not a separate row.
- **The 0.11.x squares stay only on the vanilla inventory screen and as the panel's no-embedded-storage fallback** (older Tweaks, or the storage mods absent), where they still send each mod's own open request.
- **`navigation/` was extracted from `inventory/equipment/`** (entry, shared strip, pending transitions, key interceptor) so the package stays at ten entries instead of growing a loose-file pile. The single-file `storage/` folded into the root (`EnderStorageScreen` beside `EquipmentScreen`). `EquipmentSettings` lives in `navigation/` because the `equipment/` root is at its ten-entry cap and `EquipmentEntry`, its main reader, is there. Other features keep their settings record at the feature root.
- **The panel shell is composed, not inherited.** `PanelShell` serves `EquipmentScreen`, and `PanelStorageScreen`; a base class was rejected as the three screens share no superclass state. `navigation/` stays free of `integration/` through the `StorageTabSource` and `PanelOpener` ports the integration bridges implement (rejected: calling the Tweaks bridge and the openers directly, which made a navigation <-> integration cycle).
- **The action cluster nests under `actionrail/`** (`actions/`, `refill/`, `sorting/`, `obstacles/`) so `inventory/` stays at seven folders.
- Needs Evil Eye Tweaks 0.12.0 on both sides (new menu type). Old Client with new Tweaks keeps the panel and the squares; new Client with old Tweaks has no storage tabs.

## 2026-11-05 - Client 0.11.1 storage tabs join the equipment panel's tab strip

0.11.0's row above/below the equipment panel was hidden on a 363 x 272 GUI window (the panel leaves 18 px each side, the row
needs 20). Chosen: icon-only panel tabs (names as tooltips, owner-approved) with the storage tabs as framed tabs at the strip's
right end, because the strip is inside the panel's own bounds and so always has room at any GUI scale, and it matches the
panel's look. The inventory screen keeps the row (a 166 px screen always has room). Rejected: a side column (the action rail and
sidebar already claim both edges) and shrinking the panel (changes every slot position). Reflective resolve failures now WARN once.

## 2026-11-05 - Client 0.11.0 storage tabs reuse each mod's own open request

The inventory and equipment screens gain a Sophisticated Backpack tab and an Ender Pouch tab. Both are client-only:
Sophisticated's key sends an empty `BackpackOpenPayload` (the server opens the first backpack across the inventory
and the Curios back slot) and EnderChests' key runs `openCarriedBag(POUCH)` (Curios scan, else main inventory from
the last slot; `openInventory` on the client, then `PacketOpenBag`), so the tabs repeat those requests and need no
Tweaks or server code. Visibility reuses the same lookups (`PlayerInventoryProvider.findBackpack`, the pouch scan), so
a tab appears exactly when the key would succeed. Both adapters are reflection-only (`integration/storage/`): no compile
dependency, inert on an API change, and the mod loads without either mod. Placement is a pure row above the panel
(then below) rather than the sidebar grid, because the sidebar is a configurable corner grid of command buttons and the
equipment panel's own tabs fill its top edge. Rejected: a tab back to the inventory on the storage screens (needs
per-mod screen hooks and Sophisticated's attached-tab layout) and a setting (none requested).

## 2026-11-04 - One shared `hud/ScreenCorner`

`FpsSettings.Corner`, `SidebarLayout.Corner`, `PickupSettings.ScreenCorner` and the four corners of
`MagnetSettings.Anchor` were the same four-corner idea, and the corner-to-edge arithmetic was repeated in four
layout classes. They now share `hud/ScreenCorner` (`right()`, `bottom()`, `anchorX/anchorY(size, extent, offset)`).
FPS, pick-up and the inventory sidebar use it directly; `Anchor` keeps its `HOTBAR_RIGHT` special case and maps the
other four names through `Anchor.corner()`. Constant names are unchanged because `StringChoice` stores them as the
config strings. `SlotGroup.Corner` is a different concept (a slot-group outline corner) and stays. The sidebar
(an `inventory/` feature) importing from `hud/` is accepted: the type is a leaf with no dependencies.
Same pass: the Tweaks inter-mod receive loop moved from `EquipmentTweaksBridge` to `TweaksBridge.process`, the
`*Section` config classes to `config/sections/`, and `inventory/equipment/` was split into `info/`, `layout/`,
`menu/` and `paint/` (see STRUCTURE.md).

## 2026-11-05 - Client 0.10.4 storage-screen overlaps

Effect widgets are suppressed on a fixed list of storage screens by class-name prefix (`StorageScreenPolicy`:
Sophisticated family, Dank Storage, EnderChests), not on every non-inventory container: `effectsEverywhere` is a
deliberate owner option for vanilla chests, and these mods are the ones that attach their own side panels. The same
check stops the in-world HUD drawing behind them. The action rail avoids Sophisticated Core screens' attached tabs
(not child widgets, so invisible to the collision list) by reading `getUpgradeSettingsControl().getTabRectangles()`
reflectively (`SophisticatedTabs`, no compile dependency) and sliding down below them (`ActionRailLayout` `tabs`
argument) rather than hiding. Lives in `integration/storage/sophisticated/`; the storage-mod screen class prefixes have one home, `integration/storage/StorageScreens`.

## 2026-11-04 - Client 0.10.3 clean cells, transparent corners and arrow

0.10.2 sampled opaque art as rectangles, so the 5px corner squares and the 12x10 arrow carried CozyUI panel-colour
pixels (square box, grey arrow box) and every cell sampled row 0, whose first pixel is the outline arc. Now:
cells come from interior row 1 (light (25,101), dark (7,101), 18x18; the last row of a group is 17 tall because
the outline bottom owns that row); the outline is 1px stretched edges plus 4x4 arc silhouettes; the arrow is a
silhouette. Silhouettes are `PixelMask`s painted as 1px-tall runs so nothing outside the curve is drawn. Draw
lists are pure `Blit` data from `SlotGroupArt`, so a test-scope `SlotGroupPreview` composites the exact blits
offline (see docs/GOTCHAS.md).

## 2026-11-04 - Client 0.10.2 slot groups match CozyUI

Replace the single-cell sample with `SlotGroup` (pure geometry) and `SlotGroupPainter` (blits) in
`inventory/equipment/slotgrid/`. Light and dark cells come from row 0 of the inventory background at (7,83) and
(25,83), alternating by (column+row) parity. The outline is nine-sliced from the same texture: four 5px corners
(light-cell corners from the 9x3 grid, dark-cell corners from the hotbar, chosen by the corner cell's parity so the
baked shading matches) and 1px edges stretched between. CozyUI puts the bottom edge on the last row's separator
line, so a group is cols*18+2 by rows*18+1. Vanilla textures degrade to vanilla slots with an invisible outline.
The crafting arrow is the 12x10 art at (137,31). The result slot moved from x=50 to x=64 so the arrow fits (Cozy
leaves a 19px gap between the grid and result outlines); menu indices and hit-testing follow the rect.
Rejected: hard-coded colours (ignore the pack); one texture blit per group (CozyUI geometry is a fixed 9x3).

## 2026-11-03 - Client 0.10.1 themed equipment slots

Draw every real equipment-panel slot through the existing shared painter using the interior 18x18
cell at (25,101) of the active vanilla inventory background (256x256 logical UVs). CozyUI bakes visible
slots into that background and leaves its standalone slot sprite transparent. Sampling an interior cell
removes our fixed dark/white bevels without repeating CozyUI's rounded grid perimeter. The single cell
does not reproduce the full background's alternating columns or outer frame, but inherits its shading
and separator from the active pack, with vanilla fallback. No assets are copied or generated; layout,
hit-testing, placeholders and inactive overlays stay unchanged.

## 2026-11-03 - Client 0.10 owner play-test polish

Use vanilla `Button` rendering beneath the pause eye so CozyUI and other active themes provide its frame,
hover and focus states. Keep its position and the settings screen unchanged. Equipment tabs instead use
the existing panel colors with an open selected join, occupying the existing top strip so outer reservations
remain stable. Hide every menu slot on Attributes & Effects and dedicate the body to two paged columns.
Every active MobEffect is listed, including Iron's Spells buffs and effects hidden from HUD widgets; use
the game's MobEffect atlas manager for icons. Remaining time is minutes/seconds even past an hour, with
infinity reserved for an infinite effect. Attributes remain client-known values. No optional API or Tweaks
contract change is needed. Owner acceptance is visual in-game; the agent runs the headless fast gate.

## 2026-11-02 - Client 0.9 readable settings and equipment tabs

The owner's Sodium screenshot is the visual reference: wide search, provider/section sidebar, dark flat
panels, left labels/right values, accent section markers, hover descriptions and bottom Apply/Done.
[YACL's controller guide](https://docs.isxander.dev/yet-another-config-lib/gui-builder/controllers) was the
second reference for tickboxes and type-specific controls. We implement original vanilla widgets, retain
the existing draft/server protocol, and keep units in descriptions where applicable. No upstream art or
implementation is copied. All owned providers share the generated Evil Eye logo, with installed provider
names/versions from loader metadata (remote-only providers show their ID and a server-provider label).

Equipment benchmarks: Curios' inspected screen has cosmetic and previous/next page controls; Cosmetic
Armor Reworked's inspected screen has separate cosmetic slots and skin flags. The existing behaviour
study is recorded in [upstream contracts](upstream-contracts.md#equipment-panel-040). Choose explicit
Equipment/Cosmetics tabs over those controls, with a third registry-driven information tab. Preserve the
single Tweaks menu, cursor and indices. The grid grows from twelve columns/four rows and pages only after
screen bounds; at 640x360 the maximum is 27 columns by ten rows. Visibility stays in its existing editor,
available on Cosmetics. Its long control list may still scroll; equipment slots do not.

Pause access follows the owner's final location below Create rather than the earlier above-Create test.
Zero-size previews reserve the right side of the grid. The new original 16px eye is shared with the
mod-list icon and diagnostics return to DEBUG. Jupiter only handles scalar/list defaults, so every owned
enum uses validated string storage with typed snapshots and shared catalog choice metadata.

## 2026-11-02 - 0.7.1: preserve server slot indices during Dank sync

Keep Dank's native extended-count packets and suppress auto-sort only on the client thread's
setDirty calls. Its incremental updates otherwise rearrange a partial snapshot and subsequent
packets overwrite the moved slots. The server bulk commit is already authoritative. An arbitrary
cooldown or redundant resync would not fix this receive-side mutation. Sort tokens remain single-use,
with an explicit client guard; rail presence persists for the screen lifetime independently of token
readiness, avoiding click-driven disappearance and reflow.

## 2026-11-02 - Client-only Pro Placer absorption (0.7.0)

Own placement in a feature package and described config section. Ordinary client interactions preserve
prediction, permissions and item accounting without a server protocol. Match two-edit direction learning
and per-tick continuation; use exact-ID exclusions and block items only. Stronger lifecycle/rejection
cleanup prevents stale actions. The toggle is application-session state, independent of reach-around.
Adopt its legacy binding in the existing two-load defaults chain: owned > legacy > pack.
Puzzles Lib stays for Diagonal Fences. Modern UI stays independent of the owned settings widgets;
the earlier settings decision's hypothetical removal is not this wave's plan.

## 2026-11-02 - 0.3.6: undo Ender IO's z leak on its screens; fix EMI's JEI-bridge slot lookup

**Decision.** Two compatibility fixes live here rather than in the pack because both causes are Java-side.
(1) `EnderScreenDepth` is an event pair, not a mixin: a HIGHEST-priority `ContainerScreenEvent.Render.Foreground`
listener pushes a counter-translation of the leaked z when the screen extends Ender Core's `EnderContainerScreen`,
a LOWEST-priority one pops it. EMI draws its list in that event but its tooltip in `ScreenEvent.Render.Post` at z 400,
so the leak put the list above the tooltip. **Why not a mixin on `renderLabels`:** the event pair needs no
transformer, no audit target and survives an Ender Core update that renames the method; the leak is read from the
pose matrix, so it stays correct if Ender IO changes the amount. (2) `JemiRecipeHandlerMixin` replaces the
identity (`==`) slot lookup in EMI's `JemiRecipeHandler.addIngredients` (a `private static`, hence an
`@Inject` + cancel) with an equality match that gives each widget to one ingredient. It is gated to EMI + JEI by
`EmiMixinGate`. **Rejected:** shipping a patched EMI (third-party), a KubeJS fix (the highlight is drawn in Java,
and per-frame KubeJS is out), and the owned Dank Recipe Transfer mod (it only wraps vanilla crafting handlers).

Newest first.

## 2026-11-02 - 0.3.5: Electromagnet charge widget reads Ender IO without a dependency

**Decision.** `hud/magnet/` shows an active `enderio:electromagnet`'s charge. Detection uses the registry id, the
`enderio:toggled` component and `Capabilities.EnergyStorage.ITEM` on the synced stack, so there is no Ender IO compile
dependency and no packet; the scan runs every 10 ticks and caches the drawn texts. Curios slots are read through a
loader-gated compile-only adapter. Config is a top-level `[magnet]` section, matching `[pickup]`/`[effects]`.
**Rejected:** compiling against Ender IO (breaks hosted CI resolution); per-frame scanning.

## 2026-11-02 - 0.3.3: one-line food tooltips; smooth thirst droplets ship from the pack

**Decision.** Food and Thirst drink tooltips are one line, icon + signed number + label per stat
(`FoodTooltipLayout`, pure). Saturation is the food's stored saturation (1.21 stores the absolute value,
nutrition x modifier x 2 for vanilla foods), one decimal at most. The same sprites are used so CozyUI+'s re-skin
still applies. Smooth 4x droplet sprites for `thirst:textures/gui/thirst_icons.png` and
`appleskin_icons.png` are generated by `tools/textures/GenerateThirstSprites.java` and shipped by the pack in
`evil-eye-cozy-overrides`, not in this jar. **Why not the jar:** both mods then override the same
`thirst:` path from mod resource packs, whose relative order is not defined, and the pack folder already sits above
CozyUI+ by explicit order. Thirst draws its own bar from `thirst_icons.png` (empty at u 0, half at u 8, full at
u 16, 8px stride), so frames keep art inside columns 4..31 of each 36px cell to stay clear of the overlap.

## 2026-11-01 - 0.4.0: the equipment panel absorbs Cosmetic Armor Reworked

**Decision.** Cosmetic armour is owned by Evil Eye Tweaks (storage, menu, sync) and displayed by this mod, so
Cosmetic Armor Reworked (CAR) leaves the pack. One owned server menu holds real armour, cosmetic armour, both
curio layers, the 2x2 grid and the inventory, and both curio layers are editable at the same time. The Curios
key (G) and inventory button open it; E keeps the vanilla inventory. **Why:** the consolidation ruling (absorb
small mods into owned mods), and one menu gives one cursor and one slot-index space, which a combined view
cannot get from two menus. **Rejected:** a CAR-backed companion menu (keeps CAR and still needs a custom
menu); client-only switching between CAR's and Curios' menus (two server menus cannot share a cursor or slot
indices, and opening one closes the other); an editing-layer switch with a preview of the other layer (the
owned menu makes it unnecessary); replacing E (creative inventory and the sidebar stay untouched).
**Tradeoffs:** Tweaks must be on both sides; a capacity change closes the panel and needs a reopen; JEI
recipe transfer is not provided for the panel (EMI is the pack's viewer).

## 2026-11-01 - 0.4.0: the equipment panel does not use the Curios API

**Decision.** The panel code never calls the Curios API (only the 0.3.5 magnet widget's `CuriosStacks` does, behind its own gate). Everything about curio slots (ids, order, names, render
toggles) arrives in Tweaks' menu description, and the two entry mixins target Curios classes by string with
`@Pseudo`. **Why:** a Curios jar would be one more hosted-runner dependency and a version coupling for two
call sites; the description keeps this mod valid for any curio set. **Rejected:** a `compileOnly` Curios API
(Tweaks already carries that one, where the server logic needs it); reading Curios handlers on the client
(would duplicate Tweaks' topology and could disagree with the server). **Tradeoff:** the mixin targets are
checked only by the pack's client audit (see GOTCHAS).

## 2026-11-01 - 0.3.2: the crafting-grid controls are removed

**Decision.** The Crafting Tweaks keys (rotate, balance, spread, clear, refill last, compress/decompress), the
result right-click that crafts a stack, their key category and the `key.craftingtweaks.*` adoption are
removed; the matching server actions leave Evil Eye Tweaks in the same release. Only the recipe-book button
hiding stays (now `inventory/recipebook/`, setting `[recipeBook] hideButton`). **Why:** owner ruling, the
controls are unused; the owner fills recipes with EMI's "+" (and Dank storage through DankRecipeTransfer),
which neither depends on nor shares code with these. **Tradeoff:** an old `[crafting]` section in a saved
config is ignored; `hideRecipeBookButton` moves to `[recipeBook] hideButton` and resets to its default (hidden).
The 0.2.0 entry below records the original design.

## 2026-11-01 - 0.3.1: trial fixes (hearts, trash-can icon, pick-up scale)

**Decision.** (1) Base hearts are read from `textures/gui/sprites/`; hearts missing from the atlas fall back to
the same vanilla family at draw time. (2) The trash can ships its own generated 16x16 texture
(`SidebarButton.texture()`), the other buttons stay item icons. (3) The pick-up `scale` key becomes a double
multiplier of the GUI scale (0.5 to 3.0, default 1.5) rather than adding a second size key. **Why:** a
second scale key beside the integer one would conflict; the integer had no intuitive unit. **Tradeoff:** an
existing integer `scale` value is out of range and resets to the default (the pack config is updated with the pin).

## 2026-11-01 - Wave 5: the inventory sidebar replaces FTB Library's (0.3.0)

**Decision.** FTB Library leaves the pack with FTB Essentials (owner ruling: absorb small mods into owned
mods); its sidebar buttons are rebuilt here as `inventory/sidebar/`. Buttons send vanilla commands (and
Evil Eye Essentials' `/trashcan`) and are shown from the command tree the server sends, so permissions decide
visibility with no handshake or server code. Icons are vanilla item renders. **Why:** a client-only mod
cannot ask the server for permissions, but the command tree is already filtered per player; vanilla items
need no art and no licence. **Rejected:** server-side toggle commands like FTB's `/ftblibrary day` (the
vanilla commands do the same); copying FTB's icons (All Rights Reserved); FTB's per-button grid coordinates
and edit mode (an ordered list and a column count give the same layout).

## 2026-11-01 - Wave 3: screens, input, crafting keys and first-install defaults (0.2.0)

**Decision.** Better Advancements, Controlling, Mouse Tweaks, Just Enough Professions, Default Options,
Resource Pack Overrides and Crafting Tweaks' client half are reimplemented here; Crafting Tweaks' grid
actions run in Evil Eye Tweaks, which hands this mod its sender over inter-mod comms (the reverse of the
sinks). Screens are swapped through `ScreenEvent.Opening`, inventory input uses screen events and vanilla
clicks only, and the professions category is a plain JEI plugin that EMI shows through its JEI bridge.
`config/defaultoptions/` keeps Default Options' location and syntax; the resource-pack policy is read from
`config/evileye_client/resourcepacks.json`. The HUD features moved under `hud/` so the package root stays at
ten entries. **Why:** each feature stays in its own package with pure, unit-tested decisions; the options
features must run before mod configs load, so they read plain files. **Rejected:** a compile dependency on
Tweaks for the crafting protocol (no hosted Maven artifact); keeping `key.craftingtweaks.*` names (saved
bindings are imported once instead); an EMI-native professions plugin (JEI's is already shown in EMI and
also serves JEI); Crafting Tweaks' buttons and modded-grid providers (the pack used HOTKEYS mode).

## 2026-11-01 - Tweaks data reaches the client through inter-mod sinks

**Decision.** Evil Eye Tweaks owns the receipt and food payloads and their client handlers; this mod
registers `java.util.function` sinks with it by inter-mod message. **Why:** neither mod is on a Maven
repository, so a compile dependency could not resolve on a hosted runner; IMC is the loader's own
optional-integration mechanism and needs no shared classes. **Rejected:** reflection into Tweaks
classes; duplicating payload registrations in both mods (one id, two owners); a published API jar.

## 2026-11-01 - Pick-up receipts cover only what other mods absorb

**Decision.** Partial and full inventory pick-ups come from the vanilla take packet; Tweaks sends a
receipt only for the part a backpack-like listener removed during `ItemEntityPickupEvent.Pre`.
**Why:** NeoForge 21.1 reports the real picked-up amount in the take packet, so Pick Up Notifier's
server-side prediction (which counted free slots before the pick-up) is no longer needed and was less
exact. No overlap means no handled-entity bookkeeping. **Rejected:** porting the prediction branch.

## 2026-11-01 - Coloured hearts are tinted from the active pack's hearts

**Decision.** An atlas source derives every coloured heart from the resource pack's own heart sprites
(brightness normalised to mid grey, overlay-tinted). **Why:** keeps New Hearts' shapes on every row,
and avoids copying Colorful Hearts' base textures. **Tradeoff:** colour changes need a resource
reload.

## 2026-11-01 - Keep AppleSkin's texture paths

**Decision.** The food sheet ships at `appleskin:textures/icons.png` (original art, AppleSkin layout).
**Why:** CozyUI+ re-skins exactly that path; keeping it preserves the pack's look. A resource namespace
is data, not an impersonation (same rule as Tweaks' `fuelgoeshere:forced_fuels`).

## 2026-11-01 - Port only the effect widget types the pack uses

**Decision.** GUI_COMPACT and its GUI_SMALL fallback only. **Why:** the pack's config uses compact
widgets for both HUD and screens; the two large inventory types would be unused code.

## 2026-11-01 - Restore Thirst Was Taken's AppleSkin overlays here

**Decision.** `integration/thirst/` redraws Thirst's quenched overlay, drink preview, thirst exhaustion
bar and drink tooltips. **Why:** Thirst only draws them when AppleSkin is installed (its classes extend
AppleSkin's), so dropping AppleSkin would silently remove them. Uses Thirst's own textures and API.

## 2026-11-02 - Keep IPN replacement policies inactive until the server contract is proven

Client-side code will only order source indices and present controls; the server must derive every moved stack. The first stage contains pure eligibility, request bookkeeping, directional geometry and refill preferences, without bootstrap registrations. EquipmentView and existing gesture implementations remain the integration seams; neither is changed by this stage.

## 2026-11-02 - Ship a bounded transfer/refill subset before sorting parity

The round-2 fallback permits a shippable subset. Version 0.5.0 wires vanilla-storage move-all and both-hand refill, retaining IPN sorting in the pack. Server capability is mandatory; denylists can only remove support. Dank geometry cannot authorize its nonstandard storage, so Dank and unknown menus stay inactive until their commit seams are implemented and tested. No unverified comparator is advertised as SEARCH_TAB parity.

## Inventory actions (0.5.1)

The IPN cutover uses client-local ordering and authoritative physical-store commits. Keep complex/virtual storage excluded under the round-2 rescope. Dank is the sole optional storage compile dependency, loader-gated and resolved from CurseMaven; no local jar dependency. Kotlin remains a pack dependency for other consumers.


## 2026-11-02 - Owned settings UI and optional common service

Use original vanilla-rendered widgets, not Modern UI lifecycle classes or assets. Wave-6 removal of Modern UI therefore needs no settings rewrite; this change does not remove it. Tweaks owns one optional server service for both COMMON providers; Essentials contributes through allowlisted IMC. Keep COMMON instance scope and per-provider commits, with authoritative revisions rather than a cross-mod transaction. Choice and list editing use focused modal screens so long values remain accessible at compact sizes.

## 2026-11-02 - One inventory action rail (0.6.1)

Owner decision: move-all, sort and trash share one outside-panel column; operator actions remain in the sidebar. Remove Dank-specific offsets entirely. Use a configurable side with a hide fallback when there is insufficient room or a collision, avoiding an unexpected jump onto left-side effects. Defaults move inventory effects left without rewriting saved configs. Sort targets described storage first, then main inventory; the existing middle-click target behavior is unchanged. Trash availability follows the command tree, independently of sidebar configuration.

## 2026-11-02 - Stable feedback batch (0.8.0)

Use one incoming IMC dispatcher to preserve independent contracts. The optional Interstellaris guard only
returns no orientation for entity-less cameras; no upstream pin is changed. FPS defaults off and uses vanilla
FPS samples, with explicit optional minimum/average fields. Pause fallback searches all compact positions
rather than covering vanilla widgets; a fully occupied GUI retains an inert entry and diagnostics.

## 2026-11-03 - Move matching on click, all on Shift-click

Both directional move buttons follow the owner's explicit input rule. Keep mode mapping pure and
carry direction plus Matching through a versioned JDK/CompoundTag IMC function; Tweaks still owns
all storage decisions. If v2 is unavailable, refuse matching instead of silently moving everything;
Shift-click may retain the legacy ALL path. Keep Client version 0.9.0 for the final candidate audit.
