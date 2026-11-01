# Features

Everything is client presentation. Settings: `config/evileye_client-client.toml` (defaults are the
pack's effective upstream settings). Two features use server data from Evil Eye Tweaks 0.3.0+ when the
server has it and fall back to vanilla data when it does not.

## Experimental-world prompts (`warnings/`, replaces Yeetus Experimentus)

- No confirmation when choosing data packs with experimental features in the create-world screen.
- No "experimental settings" confirmation when creating such a world.
- No "experimental settings, make a backup?" prompt when opening one.
- The world keeps its real lifecycle and saved data (Yeetus replaced the lifecycle with "stable" and
  forced NeoForge's confirmed-warning flag; neither is done here). The legacy "old customized world"
  backup prompt is unaffected.
- `[warnings] suppressExperimentalWarnings = true`.

## Pick-up log (`pickup/`, replaces Pick Up Notifier)

- Bottom-right list of what you picked up: items (with rarity colour), arrows, experience (points
  gained, shimmering orb), merged per item; named or rarer copies get their own line
  (`combineEntries = EXCLUDE_NAMED`).
- Entries last 80 ticks, then slide down off the screen over 20 ticks while fading. Up to half the
  screen height of entries; the oldest leave first.
- Sources: the vanilla take packet (everything that reached the inventory; NeoForge reports the real
  amount, so partial pick-ups into a full inventory are exact), and Evil Eye Tweaks' receipts for items a
  backpack or Dank Storage pick-up mode absorbed. Without Tweaks those absorbed items are not logged.
- Cleared on disconnect and respawn. Creative logging stays on (upstream default).
- Not ported: the per-dimension item blacklist files (the pack has none), `force_client_only`
  (receipts and take packets never overlap here, so there is nothing to deduplicate).

## Status-effect widgets (`effects/`, replaces Stylish Effects)

- HUD: compact widgets (icon + "m:ss", ∞ from one hour) in the top-right corner, five per row, 85 %
  opacity; hidden while F3 is open or when the open screen shows widgets itself. Effects applied
  without an icon are hidden on the HUD.
- Screens: the same widgets right of every container screen (the vanilla inventory list is always
  hidden), falling back to the small 24x24 widget when space is short; hidden for
  `curios:curios_container`, `tconstruct:*` and `mekanism:*` menus; effects without an icon still
  show. Hovering shows name, level, remaining time and the effect's description if a translation
  exists. JEI and EMI keep their panels clear of the widgets.
- Blink in the last 10 seconds, cyan border for ambient (beacon) effects, amplifier digit (II to IX)
  top-left, duration in grey. Mods' custom effect icons are honoured.
- Ordering, filtering and placement are rebuilt only when the effect set, the screen or the settings
  change.
- Not ported: the INVENTORY_COMPACT and INVENTORY_FULL_SIZE widget types and the menu-type debug chat
  line (the pack used neither); amplifier digit "X".

## Coloured hearts (`health/`, replaces Colorful Hearts)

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

## Food values (`food/`, replaces AppleSkin)

- Saturation drawn over the hunger bar; exhaustion as a bar behind it.
- Holding food (main hand, else off hand): flashing preview of the hunger, saturation and health it
  restores. The health preview uses the coloured hearts and is skipped while poisoned, withered,
  regenerating, at 18+ hunger or on peaceful.
- Food tooltips always show hunger shanks and saturation gems (up to ten, then "x N").
- F3: `hunger: 17, sat: 3.2, exh: 1.25/4`.
- Saturation and exhaustion come from Evil Eye Tweaks' snapshots. Without it, saturation is vanilla's
  (can lag) and the exhaustion bar and F3 value are hidden.
- The food sheet keeps AppleSkin's resource path (`appleskin:textures/icons.png`,
  `appleskin:tooltip_hunger_outline`) so CozyUI+'s re-skin still applies; the bundled default art is
  original.
- Thirst Was Taken: its quenched overlay, drink preview, thirst exhaustion bar and drink tooltips
  (which it only draws when AppleSkin is installed) are drawn here with Thirst's own textures.
