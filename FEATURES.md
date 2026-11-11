# Features

## Railways keybinds on the Controls screen (0.15.10)

With Steam 'n' Rails installed, its keybinds that it lists as non-conflicting no longer show as conflicting with each other in the Controls screen.

## Client 0.9 settings and equipment

Equipment slot groups paint like CozyUI (alternating cells, rounded outline, crafting arrow) from the active
theme (0.10.2). Earlier: equipment slot backgrounds follow the active vanilla inventory texture (0.10.1); CozyUI supplies flat
shading and subtle separators across every real slot, with the existing layout and interactions.

The 20px eye logo opens settings beneath Create's pause button, using the next free row in that column
when occupied. Under-reported previews reserve their side of the menu. The mod-list entry opens the same
settings screen. FPS and other choices use string-backed config values compatible with Jupiter.

Settings have global search, discovered provider/section navigation, cycling choices, checkboxes, editable
numbers and lists, hover descriptions, and draft-aware Apply/Undo/Done. Background blur runs before text.
Equipment has Equipment, Cosmetics and Attributes & Effects tabs attached above the frame (0.10.0).
The selected tab joins the box; other tabs sit lower. Curios slots grow across a grid, then
down, with pages only beyond available screen space (curios only); at 640x360 up to 270 curios fit on one page before
sidebar reservations. Cosmetics owns the existing Visibility editor. Information includes client-known
registered attributes and all active mob effects in separate columns. The information tab hides every menu
slot and uses the former inventory area for content. Effects include modded buffs and effects hidden from
the HUD, with their MobEffect atlas icons, localized names, numeric levels and live `mm:ss` timers (`∞`
only for infinite effects). Each column scrolls on its own (mouse wheel over it, or drag its scrollbar) when it overflows (0.13.0; it paged before).
Hover reveals full names/values. The pause eye uses the same themed vanilla button frame as pause controls.

## Placement assistance (0.7.0, replaces Pro Placer)

Reach-around bridges beyond the block underfoot on a missed ray at 45 degrees downward or steeper,
within ordinary unobstructed interaction range. Two adjacent successful placements establish a row
or column; holding Use continues it once per tick, including into air. Two adjacent creative breaks
similarly remove the repeat delay along that row. Survival breaking stays ordinary.

Four described `[placement]` settings appear in the settings screen: `allowReachAroundPlacement=true`,
`allowFastPlacement=true`, `bypassUseBlock=false`, `normalPlacementBlocks=["minecraft:scaffolding"]`.
Chest/gate interactions remain normal by default. The unbound continuous-building key adopts saved
`key.fast_placement`, including modifiers and explicit unbinding, unless the owned key is already saved.
It toggles fast placement/breaking for the application session; restart uses config. Reach-around is independent.

Sessions clear on release, rejection, item/component changes, screens, world/config changes and disconnect.
Deliberate differences: exact-ID exclusions only, assistance restricted to block items, and stronger cleanup.
No server mod, preview, custom world data or upstream assets.

Everything runs on the client. Settings: `config/evileye_client-client.toml` (defaults are the
pack's effective upstream settings). Six features use server data from Evil Eye Tweaks when the server has
it (pick-up receipts and food values fall back to vanilla data; the equipment panel, cosmetic armour display, move-all and refill need it). Feature paths are package names (`hud/` groups the in-game displays).

## Experimental-world prompts (`warnings/`, replaces Yeetus Experimentus)

- No confirmation when choosing data packs with experimental features in the create-world screen.
- No "experimental settings" confirmation when creating such a world.
- No "experimental settings, make a backup?" prompt when opening one.
- The world keeps its real lifecycle and saved data (Yeetus replaced the lifecycle with "stable" and
  forced NeoForge's confirmed-warning flag; neither is done here). The legacy "old customized world"
  backup prompt is unaffected.
- `[warnings] suppressExperimentalWarnings = true`.

## Electromagnet charge (`hud/magnet/`, 0.3.5)

- While an Ender IO Electromagnet is switched on and carried (inventory, hotbar, armour, offhand, or a Curios slot),
  a small widget shows its icon, a charge bar, the percentage and the amount in `µI` (the amount drops its unit, then
  itself, when the column is too narrow). Under 15% the bar and percentage turn red. Hidden when no magnet is on, with
  Ender IO absent, or with the GUI hidden. With several active magnets the one with the least charge is shown.
- `[magnet]`: `enabled`, `anchor` (`HOTBAR_RIGHT` default, `TOP_LEFT`, `TOP_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT`),
  `offsetX`, `offsetY`, `scale` (0.5 to 3.0). `HOTBAR_RIGHT` also steps clear of the offhand slot (left-handed) and
  the hotbar attack indicator.

## Pick-up log (`hud/pickup/`, replaces Pick Up Notifier)

- Bottom-right list of what you picked up: items (with rarity colour), arrows, experience (points
  gained, shimmering orb), merged per item; named or rarer copies get their own line
  (`combineEntries = EXCLUDE_NAMED`).
- Entries are drawn at 1.5 times the GUI scale by default (`scale`, 0.5 to 3.0; 0.3.1 raised it from 0.67),
  anchored to the corner at any scale.
- Entries last 80 ticks, then slide down off the screen over 20 ticks while fading. Up to half the
  screen height of entries; the oldest leave first.
- Sources: the vanilla take packet (everything that reached the inventory; NeoForge reports the real
  amount, so partial pick-ups into a full inventory are exact), and Evil Eye Tweaks' receipts for items a
  backpack or Dank Storage pick-up mode absorbed. Without Tweaks those absorbed items are not logged.
- Cleared on disconnect and respawn. Creative logging stays on (upstream default).
- Not ported: the per-dimension item blacklist files (the pack has none), `force_client_only`
  (receipts and take packets never overlap here, so there is nothing to deduplicate).

## Status-effect widgets (`hud/effects/`, replaces Stylish Effects)

- HUD: compact widgets (icon + "m:ss", ∞ from one hour) in the top-right corner, five per row, 85 %
  opacity; hidden while F3 is open or when the open screen shows widgets itself. Effects applied
  without an icon are hidden on the HUD.
- Screens: the same widgets left of every container screen by default (the vanilla inventory list is always
  hidden), falling back to the small 24x24 widget when space is short; hidden for
  `curios:curios_container`, `tconstruct:*` and `mekanism:*` menus and the equipment panel (the HUD widgets stay); effects without an icon still
  show. Hovering shows name, level, remaining time and the effect's description if a translation
  exists. JEI and EMI keep their panels clear of the widgets.
- Blink in the last 10 seconds, cyan border for ambient (beacon) effects, amplifier digit (II to IX)
  top-left, duration in grey. Mods' custom effect icons are honoured.
- Ordering, filtering and placement are rebuilt only when the effect set, the screen or the settings
  change.
- Not ported: the INVENTORY_COMPACT and INVENTORY_FULL_SIZE widget types and the menu-type debug chat
  line (the pack used neither); amplifier digit "X".

## Coloured hearts (`hud/health/`, replaces Colorful Hearts)

- First row: the resource pack's own hearts (New Hearts in the pack). Each further 20 health shows the
  next colour stacked over the previous one (orange, yellow, green, teal, purple, pink, red, salmon,
  light cyan, white, then wraps).
- Absorption uses its own palette after the health hearts, wrapping to a second row.
- Poisoned, withered and freezing hearts use their palettes (first row keeps the pack's own status
  heart when only one colour is configured).
- Vanilla damage/heal blink, regeneration wave, low-health shake and hardcore hearts; odd maximum
  health ends in a half container.
- Coloured sprites are derived at resource load from the active pack's heart sprites (so they keep
  New Hearts' shape and shading); changing colours needs a resource reload (F3+T).
- Not ported: tab-list hearts; Colorful Hearts' in-game colour editor.

## Enchantment descriptions (`tooltips/enchantments/`, replaces Enchantment Descriptions)

- A dark-grey line under each enchantment in item and book tooltips.
- Text comes from translation keys `enchantment.<namespace>.<path>.desc` (also `.description`,
  `.info`, and per-level `.<level>` variants, then the enchantment's own name key with the same
  suffixes), so modded enchantments and resource packs describe themselves. This mod ships original
  descriptions for every vanilla enchantment plus Farmer's Delight Backstabbing and Ars Elemental
  Soulbound (the two pack enchantments without their own).
- Lookups are cached per enchantment and level until the next resource reload.
- Options: only books, only in the enchanting table, require Shift (with a hint line), colour.

## Food values (`hud/food/`, replaces AppleSkin)

- Saturation drawn over the hunger bar; exhaustion as a bar behind it.
- Holding food (main hand, else off hand): flashing preview of the hunger, saturation and health it
  restores. The health preview uses the coloured hearts and is skipped while poisoned, withered,
  regenerating, at 18+ hunger or on peaceful.
- Food tooltips are one line: `[icon] +5 Hunger   [icon] +6 Saturation` (nutrition points; saturation points restored,
  one decimal at most). Zero stats are omitted. Thirst Was Taken drinks get the same shape,
  `[icon] +4 Thirst   [icon] +2 Quenched`; a food that restores both shows both lines.
- F3: `hunger: 17, sat: 3.2, exh: 1.25/4`.
- Saturation and exhaustion come from Evil Eye Tweaks' snapshots. Without it, saturation is vanilla's
  (can lag) and the exhaustion bar and F3 value are hidden.
- The food sheet keeps AppleSkin's resource path (`appleskin:textures/icons.png`,
  `appleskin:tooltip_hunger_outline`) so CozyUI+'s re-skin still applies; the bundled default art is
  original.
- Thirst Was Taken: its quenched overlay, drink preview, thirst exhaustion bar and drink tooltips
  (which it only draws when AppleSkin is installed) are drawn here with Thirst's own textures (the pack
  re-skins them smooth to match CozyUI+, see DECISIONS 2026-11-02).

## Advancements screen (`screens/advancements/`, replaces Better Advancements)

- Opening advancements (L, or the pause menu) shows a window that fills the screen (`uiScaling = 100`
  percent); tabs line the window, above first and then the other sides when they run out.
- Drag or scroll to move the tree. Tabs keep the server's order (`orderTabsAlphabetically = false`).
  Choosing a tab tells the server, as vanilla does; advancement ids and progress are only read.
- Icon frames and the hover title bar use the pack colours (unfinished white/blue `#0489C1`, finished gold
  `#DBA213`); connection lines are vanilla-style elbows in white (`drawDirectLines`, `hideLines` off).
- Hovering dims the tree (`backgroundFade`) and shows title, description, progress and the criteria the
  player already has (`criteriaDetail = DEFAULT`; also `OFF`, `SPOILER` for missing only, `ALL`), without
  Shift. A list taller than the screen pages every 66 ticks at `criteriaRotationSpeed = 3`.
- Layout is recomputed on advancement updates and resizes, never per frame.
- Not ported: the inventory button and above-tabs-only placement (both off in the pack), per-advancement
  colour overrides from data, widget dragging, zoom.

## Key binds screen (`screens/controls/`, replaces Controlling)

- Options > Controls > Key Binds opens with a search box focused. Text matches a binding's name, its
  category or its key; `name:`, `category:` and `key:` restrict a term; space-separated terms must all match.
- Footer: Show unbound, Show conflicts (NeoForge's own conflict rules, as the red marking), sort None / A-Z
  / Z-A, Free keys (keyboard keys no binding uses), Reset all (second click confirms), Done.
- Rows are vanilla's own entries, so rebinding, Esc to clear, modifiers, per-row reset and conflict
  tooltips behave as vanilla. The binding index is built when the screen opens or a binding changes.
- Not ported: Searchables' autocomplete dropdown, quoted phrases and negation; free keys are read-only.

## Inventory gestures (`inventory/gestures/`, replaces Mouse Tweaks)

- Right-drag with an item: one item into each slot entered. Left-drag with an item: pick matching stacks
  into the cursor; with Shift, quick-move them. Shift+left-drag with an empty cursor: quick-move each slot.
- Wheel over a slot moves items one at a time between the slot's inventory and the other one (searching
  last to first, normal direction, amount proportional to the wheel).
- Every move is an ordinary vanilla click, so the server checks it. Press, drag and release are never
  cancelled (the recipe viewers still see them); the wheel is cancelled only
  when it moved something, after EMI and JEI had their turn.
- Settings in `[gestures]`. Not ported: other mods' opt-out annotations and the debug switch.

## Recipe fill from carried storage (`integration/emi/`, `inventory/recipefill/`, 0.14.0)

With Evil Eye Tweaks 0.14.0 on the server, EMI's recipe "+" (also for JEI recipes shown through EMI's bridge) fills the
crafting table, the inventory 2x2 grid and the equipment panel's 2x2 grid from the grid, inventory and hotbar, the
carried Sophisticated Backpack and the Ender Pouch. Tweaks plans and moves everything on the server, all or nothing.
- The "+" is enabled when the combined items suffice, including recipes that only the backpack or Pouch can make; the
  missing-ingredient highlight counts carried items too.
- "+" adds one batch; Shift fills as many as fit; Ctrl alone is an ordinary "+" (EMI's own amounts). Crafting straight
  to the cursor or inventory (EMI's craft keys) keeps EMI's own handling.
- One fill at a time: while a request is pending the "+" refuses (tooltip "Filling the grid..."). A refusal shows on the
  action bar and in the "+" tooltip: not enough ingredients, no room for the grid's old items, items changed, cannot be
  filled here.
- Falls back to EMI's (or JEI's) own fill when Tweaks is older or absent, the server did not negotiate `recipe_fill`,
  the menu is not one of the three grids, or the recipe is not an ordinary shaped/shapeless crafting recipe.
- Since 0.15.2, a recipe Tweaks previews as 0 batches is left to the original handler (e.g. DankRecipeTransfer's) so Dank
  fills work; a Dank supply and a backpack/pouch supply are not combined in one fill.

## Recipe-book button (`inventory/recipebook/`)

- The vanilla recipe-book button is hidden on crafting screens (crafting table and inventory); if the book
  is already open it stays that once, so it can be closed. Setting: `[recipeBook] hideButton`.
- Removed in 0.3.2 (owner decision, unused): the crafting-grid keys (rotate, balance, spread, clear, refill
  last, compress/decompress) and the result right-click that crafts a stack. EMI's "+" recipe fill is EMI's
  own and is unaffected.

## Inventory sidebar (`inventory/sidebar/`, replaces FTB Library's sidebar buttons)

- Buttons in the screen's top-left corner of the inventory (survival and creative) and beside the equipment panel, in the pack's FTB
  layout: toggle creative/survival, set day, set night, toggle rain. Trash now lives in the action rail.
- Each sends an ordinary command as the player (`gamemode`, `time set`, `weather`) and is shown
  only while the server's command tree offers that command to this player: the first four for operators
  (or single player with cheats). Hidden buttons close up. The rail shows trash wherever the command tree offers it.
- Icons are vanilla items, except the trash can, which has its own original 16x16 texture (made by
  `tools/textures/GenerateTextures.java`); hovering shows the button's name. EMI and JEI keep their panels clear of it.
- Settings in `[sidebar]` (on/off, corner, columns, operator buttons in order; legacy trash_can entries are ignored). Not ported: FTB's drag-to-edit mode
  and its config-screen button, buttons other FTB mods add.

## Villager professions (`integration/professions/`, replaces Just Enough Professions)

- A JEI category "Professions" (shown in EMI through its JEI bridge): one page per registered profession,
  vanilla and modded, that has a job-site block; the workstation blocks rotate in the slot and the
  villager wearing that profession follows the mouse. Emerald and villager spawn egg are the catalysts.
- Recipes are built when JEI registers them; villager models are created lazily per world, never spawned.
- Not ported: per-mod item swaps, Shift for the raw id, the custom background.

## First-install defaults (`options/defaults/`, replaces Default Options)

- `config/defaultoptions/keybindings.txt` (`key_<name>:<key>[:<modifier>]`): each listed key becomes that
  binding's default ("Reset" restores it) and its value wherever `options.txt` had no saved value at
  startup. A player's saved choice is never overwritten; once saved, a key is never re-applied.
- `config/defaultoptions/options.txt` and `servers.dat` are copied into a game directory that has none.
- Not ported: default difficulty and difficulty lock (the pack left them at vanilla), the save-defaults
  command, `defaultoptions/extra`.

## Resource-pack policy (`options/resourcepacks/`, replaces Resource Pack Overrides)

- `config/evileye_client/resourcepacks.json` (Resource Pack Overrides schema 2, never written by the mod):
  `default_packs` are selected in that order when `options.txt` has no resource packs yet, keeping ones
  with an old pack format; `pack_overrides` set `required`, `force_compatible`, `fixed_position` and
  `default_position` (groups `"$$name"` supported). Required packs are re-added on every launch.
- After a failed resource reload the defaults are selected again (5 times per session), not nothing.
- The built-in vanilla pack stays below every other bottom pack.
- Not ported: `title`, `description` and `hidden` overrides and the pack-screen debug keys (unused).

## Ender IO + EMI fixes (`integration/enderio/`, `integration/emi/mixin/`)

- Ender IO machine screens no longer draw EMI's item-list stacks over EMI's tooltips.
- EMI's recipe-view missing-ingredient highlights for JEI-provided recipes (Ender IO machines) land on the
  missing slots instead of the top-left corner. Applied only when EMI and JEI are both installed.

## Equipment panel (`inventory/equipment/`, replaces Curios's screen and Cosmetic Armor Reworked's menu)

- The Curios key (G, unchanged binding) and the inventory's Curios button open one tabbed panel instead of
  Curios's screen. Equipment shows real armour and curios; Cosmetics shows cosmetic armour and curios with
  the Visibility editor. Both retain the player preview, 2x2 crafting grid, inventory, hotbar and offhand.
  Attributes & Effects hides all menu slots. E still opens the vanilla inventory with its sidebar.
- Needs Evil Eye Tweaks 0.7.0+ on the server and the client; `[equipment] enabled` (default true). Without them, with
  a window too small for the panel (a chat line explains the GUI scale once) or with the setting off, Curios
  opens its own screen as before.
- The panel starts at 340x236 including the top tabs and grows with the curio count within screen bounds,
  keeping clear of sidebar reservations. At 320x240 it falls back to Curios. Curios follow the described
  order across growing columns/rows and use page buttons for overflow. Wheel over a visible slot still
  moves items (gestures).
- Visibility... button opens an in-panel editor: per armour position Show equipment / Show skin (skin hides
  both real and cosmetic), the local choice "This client shows Cosmetics / Real equipment", and per curio type
  Shown / Hidden / Mixed (expandable to single slots; "Always shown" where Curios forbids toggling). It sends the
  full desired state once; the server validates it.
- Sidebar buttons stay visible; the status-effect HUD widgets stay on the HUD while the panel is open. Quick-move,
  drag and wheel gestures work on the panel; slots on inactive tabs/pages never receive input, and equipment slots are
  never automatic targets unless hovered.
- EMI's "+" fills the 2x2 grid and refuses larger recipes. With Evil Eye Tweaks 0.14.0 it also draws on the carried
  backpack and Ender Pouch and covers JEI recipes shown through EMI (see Recipe fill); otherwise inventory and hotbar only.
- Not ported: CAR's `/coshat` and `/clearcosarmor` commands and its own screen.

## Cosmetic armour display (`inventory/cosmeticarmor/`)

- Shows each player's cosmetic armour (own and others', first person arms included) in place of the worn armour at
  that position: Show skin hides both, an empty cosmetic slot shows the real armour.
- `[cosmeticArmor] showCosmetics = true`; off shows real equipment everywhere (skin choices still hide armour).
  Also switchable in the Visibility editor.
- Data comes from Evil Eye Tweaks (negotiated clients only); state is cleared on logout. Nothing is written to the
  entity.


## Inventory actions (0.5.1)

One rebindable sort action (middle mouse by default) orders the storage under the cursor. Main-inventory and hotbar hover select only the 27 main slots; hotbar, armour, offhand and crafting remain fixed. Client creative-search rank and localized primary collation produce source indices; Tweaks derives and commits every item. Creative catalog tabs retain clone behavior; survival wrappers map to inventory-menu indices. Supported screens are the known vanilla storage set, player inventory and Dank. Unknown and process menus fail closed. Sorting and transfers have separate client switches; the server denylist narrows both.

In 0.7.1, action buttons retain their positions and appearance while waiting for fresh server tokens;
extra clicks cannot reuse a submitted sort token. Dank applies server slot updates without locally
auto-sorting a partially received inventory, retaining native extended stack counts.

The rail accepts generic server-described storage, including panels larger than vanilla chests.
Iron Chests is currently blocked by Tweaks 0.9.0's server classifier and sort codec limits;
Client alone cannot enable its sort/transfer actions. Trash remains command-permission gated.

Refill is negotiated and suspended while a GUI is open. Native consumption refills the selected hand or offhand from the main inventory, matching full components; nonempty remainders and manual drops do not trigger it. Near-break tools prefer identical matches, then the best tagged same-kind spare; the worn tool is retained.


## Evil Eye settings (0.6.0)

Open **Evil Eye** from Pause or the mod-list config entry. Mod buttons and scrolling section tabs cover dynamically discovered settings, including sorting, transfer, refill, magnet and equipment. Collapsible groups and global search include paths and descriptions. Controls edit drafts; Apply saves validated changes, Undo discards drafts, and each row has a keyboard-accessible reset plus right-click reset. Lists preserve order and support adding, editing, removing and moving entries. Numeric typing never silently clamps.

Client settings are local. Updated Tweaks supplies authoritative Tweaks/Essentials COMMON settings: the singleplayer host may edit without cheats; remote operators need level 2. Other players can inspect values with a read-only explanation. Without the service, local settings still work. Server/world restart, resource reload and screen-reopen effects are described explicitly. Heart palette saves offer Reload resources. A dirty close offers Apply, Discard or Continue. Pack-policy files and saved player data are outside scope.

## Inventory action rail (0.6.1)

One column outside the panel, with 18-pixel buttons and 2-pixel gaps: move-all to player, move-all to storage, sort, trash. Unsupported actions close up. Sort uses the owned key action's ordering and submission, targeting storage when described, otherwise main inventory. Transfer and sort retain their separate switches, denylist and server capability gates. Trash follows the server command tree independently of the operator sidebar. Creative catalog tabs have no rail. Carried stacks, quick-crafting and equipment modals hide it. On the equipment panel (0.13.0) the panel owns the trash (its own bottom-right button), so the rail shows no trash there, and on the storage tabs and the Trash Can the column sits inside the panel to the right of the grid.

[actionRail] provides enabled, side (RIGHT default or LEFT), offsetX (extra outward distance) and offsetY (downward from panel top); all are in the settings catalog with descriptions. The rail hides as a whole if clipped or overlapping active slots, visible widgets, effects or sidebar reservations. No automatic side switching, no per-screen offsets and no edits to other mods' buttons. EMI/JEI receive its exact bounding rectangle, including gaps. Inventory effects default left; saved settings are preserved. Sophisticated Core screens (backpacks, storage) attach tabs that are not child widgets; the rail reads their rectangles reflectively and slides down below them rather than hiding or overlapping (0.10.4). Effect widgets never draw on Sophisticated, Dank Storage or EnderChests screens (`StorageScreenPolicy`).

## FPS display (0.8.0)

The optional FPS HUD defaults off. The FPS settings tab provides enabled, corner, horizontal/vertical inset,
minimum and average. Min/average use up to 60 one-second FPS samples while visible; this is not a frame-time
percentile. F1, F3 and absence of a player suppress drawing. Samples reset on world changes.

Stable compatibility: incoming remote settings now share the equipment IMC dispatcher. Interstellaris's
null-entity scene cameras return no custom ship orientation, preserving normal entity camera tilt.
Pause init logs its class, GUI size/scale, widgets, candidate rejection reasons and placement. A compact
exhaustive fallback finds any available 20x20 gap and a registered inert entry can appear when space frees.

## Transfer click modes (0.9.0)

Click either move arrow to move matching items; Shift-click to move all. Matching includes every item
component and uses the destination's existing types, topping up before filling empty slots. Requires
Tweaks 0.11.0 for matching; older Tweaks still supports Shift-click ALL. Direction and storage eligibility
are unchanged.

## Backpack and Ender tabs in the equipment panel (0.12.0)

Needs Evil Eye Tweaks 0.12.0 on both sides. The equipment panel's strip gains a Backpack tab and an Ender tab (icons are the real backpack and Ender Pouch/Bag). The Backpack tab shows the backpack's storage in the same panel grid as the Ender tab (since 0.12.1; the upgrade and settings controls this omitted are superseded by 0.15.0 below). The Ender tab shows the Pouch (else the Bag) as a 9-column grid that grows then scrolls with the wheel; the source slot in your inventory is tinted and locked. Switching tabs keeps the item on your cursor. In survival, **E opens the panel** (and closes it, or any open container, as in vanilla); Esc closes it; the Curios key opens the same panel; creative keeps its own screen. Fallbacks: with older Tweaks or without the storage mods, the panel behaves as 0.11.x (storage squares on its strip, native screens), and if the panel does not open within half a second E opens the vanilla inventory.

## Backpack upgrades and settings on the panel (0.15.4)

The Backpack tab shows Sophisticated Backpacks' controls in one full-height vertical column between the storage
scrollbar (a 4 px gap, 0.15.9) and the action rail. One contiguous block of every upgrade installation slot on the page (empty slots included) fills it; the settings button sits left of the storage grid, level with the grid's top (0.15.9), and hides while an open upgrade tab covers it;
an enable switch (when supported) and a launcher form a narrow strip attached beside each slot row. Taller panels fit more upgrades;
up/down arrows at the bottom (or the wheel over the column) page through overflow upgrades. Empty slots are shown so upgrades can be installed and
removed with the panel open. A launcher opens that upgrade's native tab (crafting, filters, magnet, feeding, smelting and
every other registered upgrade) inward over the left of the panel; slots it covers cannot be clicked until it closes, a tab
taller than the frame scrolls with the wheel, and Escape closes it before the panel. Settings opens inside the panel over Sophisticated's real settings menu. Native categories stack vertically in a scrolling dock beside the ghost-slot grid; wheel over either region scrolls it independently. Templates remain below, and Escape or the native return tab goes back to storage with the cursor item kept. Shift-wheel pans unusually wide category controls. This is the one place the panel's upgrade and settings controls are described; the older 0.12.x and 0.13.0 notes that
omit them are superseded. Native search and sort stay off the panel; the action
rail (to the right of the dock) sorts and transfers. Tank and battery fluid/energy columns are not drawn on the panel (their tabs
work).

## Panel action rail and Trash Can (0.13.0)

Needs Evil Eye Tweaks 0.13.0 for the panel trash and for the rail on the Backpack/Ender menus. On the Backpack and Ender tabs the action rail (move-all, sort, transfer) sits inside the panel, right of the grid and its scrollbar (the `side`/`offset` rail settings do not apply there); the equipment tab keeps the rail outside on the right. Backpack sort runs Sophisticated's own sort on the server. Sophisticated's native search and sort stay off the panel by owner decision (its upgrade and settings controls were added in 0.15.0, see above). The rail never shows its trash button on a panel screen: a trash button sits in the panel's bottom-right corner instead, shown while the server offers `/trashcan` (Evil Eye Essentials). With Tweaks 0.13.0 it opens the **Trash Can** inside the panel (36 disposal slots over your inventory, red theme, no tab selected; items left in it are destroyed when you leave); pressing it there returns to the Equipment tab. With older Tweaks it runs `/trashcan` (the standalone screen).

## Storage tabs (`inventory/storagetabs/`, 0.11.0; fallback since 0.12.0)

Two item-icon tabs: on the equipment panel inside its own tab strip at the right end (0.11.1; the panel's Equipment / Cosmetics / Attributes & Effects tabs are icon-only with name tooltips), on the survival inventory in a row above it (below when there is no room; hidden when neither fits): the equipped Sophisticated Backpack and the EnderChests Ender Pouch. Each sends the request its mod's open key sends (`BackpackOpenPayload()`; `PacketOpenBag(location, POUCH)` after the client-side `openInventory`), found through reflective adapters in `integration/storage/`, so the mod loads without either storage mod. A tab shows only while the key would find its target (checked once per tick, so equipping or dropping updates it live), never while the equipment visibility editor is open, and recipe viewers get the row as an exclusion area. Since 0.12.0 the equipment panel hosts the storage itself and these squares appear on its strip only as a fallback. No setting yet; creative inventory and the storage screens themselves carry no tab (no way back to the inventory yet).
