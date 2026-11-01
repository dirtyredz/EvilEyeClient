# Architecture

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
| Food | `FoodMath`, `FlashAlpha` | `HeldFood`, `FoodHud`, `FoodTooltips`, `FoodDebugText` |
| Advancements | `layout/WindowLayout`, `TabPlacement`, `CriteriaList`, `ConnectionLines`, `ScrollMath` | `BigAdvancementsScreen`, `TabContents`, `EntryWidget`, `EntryTooltip`, painters |
| Key binds | `KeySearchQuery`, `KeyEntryFilter` | `SearchableKeyBindsScreen`, `KeyIndex`, `FreeKeysList`, accessors |
| Gestures | `GesturePolicy`, `DragState`, `WheelMover`, `ScrollAccumulator` | `MouseGestures`, `ScreenSlots` |
| First-install defaults | `KeyDefaults` | `FirstInstallDefaults`, options/key-mapping mixins |
| Resource-pack policy | `PackPolicy` | `PackOverrides`, pack/repository/options/reload mixins |
| Professions | `ProfessionRecipes.group` | `ProfessionsJeiPlugin`, `ProfessionCategory`, `VillagerRenderCache` |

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

Tweaks owns the optional payloads (`evileye_tweaks:pickup_receipt`, `evileye_tweaks:food_snapshot`, and the
server-bound `evileye_tweaks:crafting_action` described below)
and their client handlers. Its handlers hand immutable values to sinks this mod registers by
inter-mod message during loading (`integration/tweaks/TweaksBridge`): `Consumer<ItemStack>` for
receipts, `BiConsumer<Float, Float>` for (saturation, exhaustion). Neither mod compiles against the
other. Without Tweaks: no receipts (vanilla take packets still drive the log), and food falls back to
vanilla-synced saturation with exhaustion hidden. Client food data is never written.

## Options-time features

`options/defaults` and `options/resourcepacks` act inside `Options.load` (before and after both the full
start-up load and NeoForge's key reload once mods have registered their mappings), inside
`PackRepository.reload`/`rebuildSelected` for the client repository only, and after
`Minecraft.clearResourcePacksOnError`. They read plain files (`config/defaultoptions/`,
`config/evileye_client/resourcepacks.json`) because they run before the mod config is loaded, and they
never write options.txt themselves.

## Crafting controls and Evil Eye Tweaks

The crafting keys and the result right-click only ask; Evil Eye Tweaks 0.5.0+ owns the
`evileye_tweaks:crafting_action` payload and performs every move on the server. Its client half hands
this mod a `BiPredicate<String, Integer>` sender (action id, menu slot) through the same inter-mod hand-off
as the sinks; the sender returns false when the server lacks the channel, and the key press is then left to
others. Screen events (`ScreenEvent.KeyPressed.Pre`, `MouseButtonPressed.Pre`, `Init.Post`) are the only
hooks; the one mixin is an accessor that identifies the recipe-book button.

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
