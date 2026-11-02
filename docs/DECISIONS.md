# Decisions

Newest first.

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
