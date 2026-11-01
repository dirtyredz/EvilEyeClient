# Decisions

Newest first.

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
