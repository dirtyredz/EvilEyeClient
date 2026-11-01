# Gotchas

- **GameTests cannot see client mixins.** The GameTest server is a dedicated server; `client` mixin
  entries are not applied there. A wrong client injection point only shows in a real client: run the
  pack's client transformation audit (`tools/client_mixin/run.cjs` in the pack repo) after changing
  any mixin, and keep `defaultRequire: 1` so a missed target fails loudly at startup.
- **`WorldOpenFlowsMixin` uses a local ordinal.** `openWorldCheckWorldStemCompatibility`'s second
  boolean local is "lifecycle is not stable" in NeoForge 21.1.265. Re-check the decompiled method after
  a NeoForge bump.
- **Tooltip lists can be immutable.** `ItemStack.getTooltipLines` returns `List.of()` for hidden
  tooltips; never add to the returned list in place (`ItemStackTooltipMixin` copies).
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
