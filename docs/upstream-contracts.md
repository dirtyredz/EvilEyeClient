# Upstream contracts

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
on; white text, rarity colours; bottom right, offsets 8/4, half the screen height, scale 4 (of 6);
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
