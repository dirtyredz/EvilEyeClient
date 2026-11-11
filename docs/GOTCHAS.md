# Gotchas

## Client 0.10 UI

- CozyUI+ v1.11's `container/slot` sprite is entirely transparent. Sample an interior cell at (25,101)
  in `textures/gui/container/inventory.png` using 256x256 logical UV dimensions, even for its 1024px
  replacement. The first cell includes the grid's rounded outer border; do not repeat that border.
- CozyUI inventory.png slot art (logical px): cells start (7,83), 18px pitch, the row separator is a cell's last
  pixel row; outline x 6..169, y 82..136 (hotbar y 140..158); crafting outline x 96..133, y 16..52; result outline
  x 152..171, y 26..44; arrow (137,31) 12x10. Columns alternate light/dark; the hotbar starts dark.
  The art is opaque and panel-coloured around the outline arc (about 3px) and the arrow: never blit those as
  rectangles. Cell row 0 / column 0 carry the arc; sample interior row 1 (the light cell is at column 1).
- To check slot-group painting without a client, run `SlotGroupPreview` (src/test, not a test) with the
  CozyUI inventory.png: it writes a 4x PNG of the exact blit list; pass `legacy` for 0.10.2's sampling.
- The pause logo must call vanilla `Button.renderWidget` and suppress only its text; a custom flat fill
  bypasses the active pack's button sprites. The shared logo texture and settings controls are unchanged.
- Equipment's outer rectangle includes tabs. The box starts at `EquipmentTab.FRAME_TOP`; reserve the
  complete rectangle for sidebars/viewers and click-outside handling. Do not move only the drawn tabs
  outside the interaction bounds (a carried-stack click could otherwise drop an item).
- Attributes & Effects hides all slots through the existing off-panel/view-mask path. Its MobEffect list
  deliberately does not apply HUD icon/visibility filters. Effects refresh each client tick, while the
  remaining duration is read from the live instance. Non-MobEffect spell mechanics remain unavailable.

## Client 0.9 UI

- NeoForge 1.21.1 `Screen.render` calls `renderBackground`, including blur. Never draw labels and then call
  `super.render`; explicitly finish background first and render widgets afterward. A source-order guard
  covers this seam; Modern UI compatibility still requires the owner's in-game acceptance.
- A visible zero-size widget is not empty space. QuickSkin's PlayerWidget draws a large preview despite
  reporting 0x0. Pause placement reserves that side, and the eye uses Create's left column, below its button.
- Jupiter's NightConfig bridge does not create entries for native enum defaults. Declare owned choices
  with `StringChoice`; saved names remain unchanged and `SpecCatalog` retains the allowed choices.
- Attribute values here are the client-known values. Spell mechanics which do not expose an active mob
  effect cannot supply a duration through the vanilla effect registry and are not invented by the panel.

- **Placement toggle state is session-only; its binding is persistent.** KeyDefaults must use the startup
  options snapshot on both loads to preserve legacy modifiers and explicit unbinding. GameTests cover
  obstruction and rejected block use, not client aiming. Audit both delay accessors with the pack's
  `tools/testing/client_mixin/run.cjs`; bridging, slabs/stairs, fences, chests/gates and multiplayer corrections
  still need owner acceptance.

- **GameTests cannot see client mixins.** The GameTest server is a dedicated server; `client` mixin
  entries are not applied there. A wrong client injection point only shows in a real client: run the
  pack's client transformation audit (`tools/testing/client_mixin/run.cjs` in the pack repo) after changing
  any mixin, and keep `defaultRequire: 1` so a missed target fails loudly at startup.
- **`WorldOpenFlowsMixin` uses a local ordinal.** `openWorldCheckWorldStemCompatibility`'s second
  boolean local is "lifecycle is not stable" in NeoForge 21.1.265. Re-check the decompiled method after
  a NeoForge bump.
- **Tooltip lists can be immutable.** `ItemStack.getTooltipLines` returns `List.of()` for hidden
  tooltips; never add to the returned list in place (`ItemStackTooltipMixin` copies).
- **Atlas-source files are not "textures/<id>.png".** GUI atlas sprite ids (`hud/heart/full`) live under
  `textures/gui/sprites/`; `SpriteSource.TEXTURE_ID_CONVERTER` points at plain `textures/` and silently
  missed every base heart in 0.3.0 (all tints skipped, magenta in game). Use `HeartSprites.spriteFile`.
  `HealthHud` also falls back to the vanilla heart when a tint is absent from the atlas.
- **Atlas sources run during resource reload.** `TintedHeartSource` reads the config snapshot at that
  moment; palette edits need F3+T. A missing base sprite is logged and its tints are skipped (the heart
  then draws as the missing texture).
- **Fading items need the off-screen buffer.** Item models render opaque; `FadeBuffer` flushes the GUI
  batch before switching framebuffers. Anything drawn into it must be flushed before compositing.
- **Thirst adapter classes must stay unreferenced without Thirst.** `ClientBootstrap` only reads the
  `ThirstOverlays.MOD_ID` constant (inlined) before checking `ModList`; do not add Thirst types to
  bootstrap signatures.
- **Effect layout signatures use duration plus player age.** Client effect durations tick with the
  player; if a mod changes durations without ticking, the layout still rebuilds on the next real change
  (amplifier, flags, add/remove), never per frame.
- **`assets/appleskin/` is deliberate.** Removing it breaks CozyUI+'s food re-skin; do not "clean it up".
- **Options load twice at start-up.** `Options.load` runs once in the `Options` constructor (vanilla
  mappings only, before mods construct) and again as `load(true)` after mod loading (NeoForge's key
  reload). `FirstInstallDefaults` captures which keys options.txt held on the first call, so a save made in
  between cannot hide a never-chosen key, and applies defaults after both.
- **Pack default keys also change "Reset".** `keybindings.txt` replaces each listed mapping's default key
  and modifier (`KeyMappingAccessor`), so Reset and Controls' conflict view use the pack's choice.
- **Resource-pack ids must be NeoForge's.** A stale id in `resourcepacks.json` is skipped silently. Mod
  packs are `mod/<namespace>:<path>`; file packs are `file/<exact installed file name>`.
- **The recipe-book button is only hidden when the book is closed.** Hiding it while the book is open would
  leave no way to close it.
- **Gesture clicks go through `slotClicked`.** The creative inventory overrides it; calling the game mode
  directly would break the creative survival tab.
- **Sidebar buttons follow the command tree, not the op list.** The server sends each player only the commands
  they may run, and resends it when their permission level changes; a button appears or disappears the next
  time the inventory opens. On a server without Evil Eye Essentials the trash can never shows.
- **The magnet widget reads Ender IO by id, never by class.** The item is `enderio:electromagnet`, "on" is the
  `enderio:toggled` boolean component (default false) and energy is NeoForge's item `EnergyStorage` capability (backed
  by `enderio:energy`). Re-check those ids after an Ender IO bump. `CuriosStacks` is compile-only (Modrinth `curios`)
  and must only be reached behind a `ModList` check, like the Thirst adapter.
- **Ender IO leaks pose z into `ContainerScreenEvent.Render.Foreground`.** `EnderContainerScreen.renderLabels`
  ends with an unbalanced `pose().translate(0, 0, zOffset)` (200 + 150 per overlay layer). Anything drawn in that
  event on an Ender IO screen sits that much closer to the camera; EMI's item list did, and covered its own tooltip
  (drawn later at z 400). `EnderScreenDepth` cancels it for the duration of the event; do not move EMI-facing
  drawing into that event on Ender IO screens without reading it. If Ender IO balances the pose, the guard sees z = 0 and does nothing.
- **EMI's JEI bridge (`dev.emi.emi.jemi`) is the target of `JemiRecipeHandlerMixin`.** It is `private static
  addIngredients` in EMI 1.1.24; re-check the signature and the `==` lookup after an EMI bump (the audit fails loudly
  because of `defaultRequire: 1`). Drop the mixin when EMI compares by equality upstream.
- **The Curios entry is intercepted before the cursor is touched.** `CuriosButton`'s handler clears the cursor and
  the recipe book before asking for Curios's screen, so `CuriosButtonMixin` cancels at `HEAD` (only from the
  player and creative inventories); Tweaks moves a carried stack to the new menu itself. The G key is still
  consumed by Curios and only its `sendToServer` is wrapped, so the saved binding and other mods' key hooks are
  unaffected. Cancelling later would drop or duplicate the carried stack.
- **Armour rendering must be restored.** `CosmeticArmorRenderScope` swaps the player's armour list for the
  display and restores it in a `finally`; nesting is counted because the hand renders can run inside another
  swap. A new render path that reads armour must go through the scope, and an exception must never leave the
  swapped list on the entity.
- **Hidden curio slots are moved off the panel, not removed.** The menu keeps every slot (stable identities), so
  `EquipmentScreen` places out-of-viewport slots at `OFF_PANEL` coordinates and `EquipmentView` marks them
  unreachable; gestures and `ScreenSlots` must ask the view, or a wheel/drag would hit an invisible slot.
- **Only the pack's client audit checks the mixins.** The panel's screen logic is JUnit-tested through pure
  classes, but `PlayerRendererMixin` and the two `@Pseudo` Curios mixins are never applied by GameTests: run
  `tools/testing/client_mixin/run.cjs` in the pack repo after touching them or after a Curios, NeoForge or Tweaks bump.
  `@Pseudo` also hides a missing Curios target at startup, so the audit is the only place a rename shows.
- **Not a crafting-grid return.** The panel has a 2x2 grid and no recipe book; the 0.3.2 removal of the
  crafting-grid keys still stands.

- **IMC is a consuming stream.** `TweaksBridge.process` is the single consumer. A new Tweaks feature adds an `accept(method, value)` to its own bridge and chains it in `TweaksBridge.process`; never add a second `InterModProcessEvent` listener (the messages are consumed on read).

## Inventory actions (0.5.1)

Dank slots share a dummy container. Never group by that container or apply repeated setItemDank writes: auto-sort can rearrange later sources. Preserve ghosts, enforce getMaxStackSizeSensitive and LockedSlot restrictions, and retain native extended-count sync. Creative inventory wrappers use inventory-menu indices, not inventory backing indices.

Dank 20 also auto-sorts its client dummy inventory: extended slot packets call menu.setItem ->
DankSlot.set/initialize -> setItemDank -> setDirty(true). The dummy defaults to autoSort=true.
Suppress that flag on the client thread, including initial sync; otherwise later packets overwrite
locally rearranged slots. Do not suppress integrated-server sorting. Audit the new Dank mixin against
the pinned jar before pack deployment; pure tests do not prove transformer application.

A null sort/transfer descriptor can mean a consumed request token, not unsupported storage.
Never use transient token readiness alone to determine rail presence or its viewer exclusion area.

Iron Chests 16.0.7 needs a Tweaks storage-classification change, not a Client screen whitelist.
Tweaks 0.9.0 accepts exact vanilla menu/backing classes and at most 54 storage slots; its sort
request/state index codec also caps lists at 81 (diamond/crystal/obsidian have 108). Update both
ends of that codec before enabling those menus. The Client already consumes generic descriptors
and uses the screen's actual panel dimensions. Dirt Chest uses a restricted custom slot and is
not plain storage. Trash permission is independent of storage negotiation; if trash alone is
missing, check the command tree, saved rail/effects settings and available screen space.


## Panel rail, Trash Can and info scroll (0.13.0)

- The rail is inside the panel only where the screen set `EquipmentView.actionArea` (storage screens). Elsewhere it is outside on the right; do not assume the `side`/`offset` settings apply on a storage tab.
- The rail never shows its own trash button on a panel screen (`EquipmentView` present); the panel's corner button does that job. If neither shows, check the command tree for `trashcan`.
- Items left in the Trash Can are destroyed when you leave it; it is a menu of disposal slots, not storage. Disposal slots take direct clicks but are never an automatic gesture target.
- `PanelTab.TRASH` is not in `PanelTab.strip()`; code that builds the strip must use `strip()`, not all `PanelTab` values. No strip tab is selected while it is open.
- The info columns draw under a GUI scissor; anything added inside them must go through the viewport math or it is clipped, and the hit test counts only the visible rectangle.

## Settings editing

Use ConfigValue.getRaw() only for editable stored values; get() may intentionally retain an effective value until restart. ListValueSpec.test() does not enforce its size range in this NeoForge version: explicitly check getSizeRange() as well. spec.save() fires the reload event; do not fire a duplicate. Heart palettes require resources to reload. GameTests validate common-side loading and save behavior, not rendered widgets or cross-process packet exchange. When a pause menu has no collision-free rectangle, use the mod-list config entry.

If both a settings save and its rollback fail, the editor rereads and validates the owned config file before publishing reconciled snapshots. If disk state cannot be established, editing becomes read-only and the failure is explicit; it never reports a successful commit.

- **Saved effects settings are preserved.** 0.6.1 changes the inventory-effect default to left, not an existing screenSideRight value. A saved right-side widget overlapping the rail hides the rail; change effects.inventory.screenSideRight to false in settings. Rail fallback is hide, never overlap or automatic side switching.

## Stable feedback

- IMC streams consume rejected messages too: keep exactly one incoming dispatcher. A downstream Stream.filter
  is not a queue filter. Mixed-queue tests exercise FML's consuming queue, not only accept functions.
- Steam 'n' Rails 0.3.0-beta.2's `MixinKeyBindsListKeyEntry` targets the pre-1.21 `screens.controls.KeyBindsList$KeyEntry`, so it never applies and the pack audit lists it as a missing target (allow-listed in the pack, `dk-2d33cee0`; that warning cannot be silenced without patching its jar). `integration/railways` re-applies the rule on `screens.options.controls.KeyBindsList$KeyEntry` by wrapping the `same` call in `refreshEntry`, reading `CRKeys.NON_CONFLICTING_KEYMAPPINGS` reflectively. If Railways fixes its target, both wraps run and agree; remove ours then.
- Interstellaris 0.6.1 orientation dereferences a null Ponder scene-camera entity. Guard orientation at HEAD,
  never disable ship tilt globally. Audit the exact descriptor after upstream updates.
- Pause render checks must retain an entry after an initially crowded init. Never log or exhaustively search
  unchanged fully occupied layouts every frame. No physical placement exists in a fully covered GUI.

- **A missing v2 transfer capability cannot mean ALL for a plain click.** Matching requests fail closed
  against older Tweaks; Shift-click retains legacy ALL. Shift state must be sampled on activation,
  not during screen initialization. Matching needs Tweaks 0.11.0 on both sides.

## Storage tabs (0.11.0)

- **The equipment panel leaves no room around it; tabs there live in its own strip (0.11.1).** 0.11.0 put the tabs in a row above/below the panel, but the panel is 340 x 236 and centred: on a 363 x 272 GUI window (1091 x 816 at scale 3) that is 18 px above and below, less than the 20 px row, so the tabs were hidden with no error. Never place anything for the equipment panel outside its bounds; `StorageTabLayout.inStrip` is the placement and `StorageTabEquipmentGeometryTest` the guard.
- **The tabs mirror other mods' key handlers by reflection; re-check them after a bump.** The mirrored signatures are in `docs/upstream-contracts.md` (Storage tabs). Any miss makes the adapter inert and its tab stays hidden; since 0.11.1 `ReflectionWarnings` logs one WARN per adapter (grep the log for "Storage tab adapter"). The Sophisticated keybind sends nothing while a container screen is open with no hovered backpack slot, so the tabs deliberately send what the key sends outside a screen.
- **The rail never sees the tabs; the tabs read the rail.** Tab widgets implement `ScreenObstacles.PlacedAfterRail`, which `ScreenObstacles.of` skips, so the rail is placed from slots, other widgets, effects and the sidebar alone. The tabs then avoid the rail's `ActionRail.areas`. Keep it one-way: a new widget that must sit around the rail implements the marker; the rail must not import `storagetabs`.

## Embedded storage tabs (0.12.0)

- **`StorageScreens` class-name checks must walk superclasses.** Our subclass lives in our package, so a name-prefix test on the screen's own class misses it; `isSophisticated(Class)` walks up (`SophisticatedTabs` uses it).
- **`InventoryScreen` opening is intercepted in survival.** Any other mod that opens `InventoryScreen` there also gets the panel (the 10-tick fallback opens vanilla once if no panel appears). Creative is untouched. Sophisticated's buttons on `InventoryScreen` now show only in creative or when the panel is unavailable.
- **Slots off the panel must be moved off, not just undrawn.** Scrolled-out Ender slots and inactive tabs' slots are repositioned away so hover, drag and wheel gestures cannot reach them.
- **`StorageScreenBase` calls overridable hooks from its constructor.** The slot-placement hooks run before
  `PanelBackpackScreen`'s fields exist (they read null); every override checks `layout` first. The same private geometry pass
  resets `imageWidth`/`imageHeight` on resize and upgrade changes, so the host re-applies its size in every hook.
- **Native tab state is private and rebuilt.** An upgrade change replaces the settings-tab controller, its tabs and the
  enable switches (old switches stay in `children()`; the dock removes them). Never cache a tab or container across
  `sync`; look tabs up by container each layout.
- **Upgrade slots are not in `menu.slots`.** Sophisticated numbers them after it (`menu.upgradeSlots`, resolved by
  `menu.getSlot`); anything indexed by slot index must be sized by `getTotalSlotsNumber()`, and gesture code that walks
  `menu.slots` never sees them.
- **Moving a widget never moves slots.** `CompositeWidgetBase.setPosition` moves current children only: a closed tab's
  hideable widgets are not children (shifted by hand) and menu slots stay put (the tab's `moveSlotsToTab` re-runs).
- **Backpack and Ender tab switches are server switches.** A refused switch comes back as a status token; `PanelTransitions` times out after 40 ticks and resets on logout, so a stuck pending state means the Tweaks side never answered.

## Cosmetic curios (0.11.2)

- **No cosmetic curio slots is a pack-data fact, not a layout bug.** Curios 9.5.1 gives a slot type cosmetic slots only when its slot data sets `add_cosmetic` (builder default false; none of Curios's own `data/curios/curios/slots/*.json` set it), persisted per player as `HasCosmetic`. Tweaks only creates cosmetic menu slots where `handler.hasCosmetic()`, so the Stable pack's Cosmetics tab has an empty grid. 0.11.2 shows a note (`EquipmentDescription.emptyNoteKey`) instead of bare space. To get slots, enable `add_cosmetic` in the pack's Curios slot data. Existing players keep `HasCosmetic=0` in their saved handlers until Curios re-applies slot data (check the player's `.dat` before blaming the panel).

## Recipe fill (0.14.0)

- **EMI's `getFirstValidHandler` is called with a null screen** when no container screen is open; the selector returns the
  original choice then.
- **The selector mixin must not depend on JEI.** `EmiMixinGate` gates `JemiRecipeHandlerMixin` on JEI and everything else on
  EMI alone; adding a mixin to the EMI config means deciding which gate it needs.
- **A pending request must refuse, not fall through.** `canCraft` returns false while pending; returning the original handler
  instead would let EMI's native fill run as a second transfer.
- **Client mixins are not exercised by GameTests** (dedicated server). Verify with the pack's client transformation audit
  against pinned EMI 1.1.24 / JEI 19.70.0.464 and in game.
- **build-host syncs from a mapped directory.** A worktree under `.worktrees/EvilEyeClient/<branch>` is not a mapped root; sync the
  branch by ref from the main checkout.

## Load-bearing for DankRecipeTransfer

DankRecipeTransfer (separate mod, no compile dependency) recognises our EMI handler by the string
`io.github.dirtyredz.evileyeclient.integration.emi.EquipmentEmiPlugin$Handler` (its `EquipmentEmiCompatibility`). Renaming,
moving or un-nesting that class silently breaks Dank fills; change DankRecipeTransfer in the same step.
`DankRecipeTransferContractTest` guards the name.

## Vertical Backpack dock (0.15.3)

The dock is one contiguous 18 px slot column (0.15.6; 0.15.3-0.15.5 stacked slot, switch and launcher per upgrade, 60 px apart,
which scattered the slots). Each slot's enable switch (6x12) and tab launcher (6x6 chevron) are a strip attached to the slot's right edge.
Paint `BackpackControlsLayout.slotBlock(page)` as one SlotGroup; the strip overlaps the outline's last pixel on purpose (0.15.9: the dock ends at 313 and the action rail starts at 317, 5 px from the right edge via `PanelActionLayout.RIGHT_MARGIN`; widening the strip or the scrollbar gap needs the rail margin cut further). The settings button is left of the storage grid (x 90, y 54), under the open upgrade tab's stage, so the screen hides it while a tab covers it.
Sophisticated's settings glyph (UV 16,96) is dark grey: it needs a light button face (0.15.5 drew it on the dark one and it vanished). Keep the column right of the storage scrollbar,
not merely right of the inventory. The native settings button still opens a separate server menu;
its ghost slots and settings containers cannot be hosted on the current BackpackContainer.

## Embedded backpack settings (0.15.4)

The settings host must use the arriving SettingsContainerMenu, never a locally fabricated menu.
Its slots live in `ghostSlots`, not vanilla `menu.slots`; preserve their indices for packets and overlays.
SettingsScreen initializes controls from its constructor and resets dimensions before resize: measure
and apply panel geometry in init. Closed tabs have detached hideable children that must also move.
Native category tooltip methods ignore parent visibility; the host-only tooltip seam enforces the clip.
Hide individual tabs during out-of-viewport input dispatch, not merely their parent controller.
Template text inputs extend beyond the template widget's nominal 18-pixel width: reserve the whole
footer. The settings dock uses native categories; storage upgrade slots are available after returning.
`SettingsContainerMenu` has no player slots, so the settings view never shows the inventory or hotbar (native does not either).
`SettingsTabControl` draws closed tabs at z -11 (behind the native frame); painted after our frame they vanished until lifted (0.15.6: +12 in `SettingsDockViewport.render`).
`BackpackSettingsLayout` height follows `EquipmentStorageLayout.verticalMargin` like the storage tabs (0.15.6; it kept 4 px in 0.15.4-0.15.5).

- Storage panel height: it is centred by vanilla, so the bottom margin equals the top one. Anything that adds height must go through `EquipmentStorageLayout.verticalMargin`, or the hotbar row slides under the HUD hotbar and EMI's bottom bar (0.15.5).

## Settings back flash (0.15.7, corrected 0.15.8)

Leaving the panel's settings screen sends Sophisticated's `BackpackOpenPayload`; the server opens a plain native
`BackpackContainer` and Evil Eye Tweaks (`BackpackSettingsReturn`) swaps in the embedded menu in a server task, so the
client first builds a native `BackpackScreen`. Facts that bit, from the decompiled jars:

- **Three controls send the payload, only one through our override.** Escape reaches `sendStorageInventoryScreenOpenMessage`
  (overridden); the settings screen's **Back tab** (`BackToBackpackTab.onTabIconClicked`) and the open-backpack key send the
  payload directly. 0.15.7 armed its swap from the override, so the Back tab never armed it. Do not key a swap on one control.
- **The settings screen is still the current screen when the native one opens.** `SophisticatedMenuProvider(..., false)` makes
  `ServerPlayer.openMenu` skip the client-side container close, so no close packet clears `mc.screen`; `Minecraft.setScreen`
  posts `ScreenEvent.Opening(current=settings, new=native)` and calls `settings.removed()` only afterwards. The 0.15.7 note
  that the close packet had already cleared it was wrong. `SettingsReturnSwap` therefore swaps when `event.getCurrentScreen()`
  is the panel settings screen and the new screen is a native `BackpackScreen` over an exact `BackpackContainer` with the same
  contents UUID (`SettingsReturnPolicy`); no armed state. The only time state is diagnostic: `SettingsReturnSwap` records the tick the
  settings screen closed without a swap and, for `SettingsReturnPolicy.WINDOW_TICKS` (40) afterwards, reports a Sophisticated
  opening as `CLOSED_EARLIER` (logged, never swapped); the policy owns the constant, the swap owns the closed-screen state.
  Whether a screen is Sophisticated comes from `StorageScreens.isSophisticated` (class and superclasses), not a local check.
- The stand-in `PanelBackpackScreen` is replaced when the embedded menu arrives (a different menu from Tweaks' screen factory).
- If a future Sophisticated sends the close first, the settings screen is closed before the opening: the log then says
  `origin=CLOSED_EARLIER ... rejected` (reported, not swapped).

Every decision logs at INFO with the prefix `[EvilEye/settings-return]` (one line each; nothing per tick). Read those lines
first when this regresses.
