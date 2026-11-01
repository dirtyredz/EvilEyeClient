package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static io.github.dirtyredz.evileyeclient.GameTestFixtures.EMPTY;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.check;
import static io.github.dirtyredz.evileyeclient.GameTestFixtures.player;

/** Real effect instances: filtering, vanilla ordering, fallback and rebuild-only-on-change. */
@GameTestHolder(EvilEyeClient.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EffectArrangementGameTests {
    private static final EffectGridLayout.Area WIDE = new EffectGridLayout.Area(300, 40, 150, 166, true);

    private EffectArrangementGameTests() {
    }

    @GameTest(template = EMPTY)
    public static void hudHidesParticleFreeEffectsAndSortsLikeVanilla(GameTestHelper helper) {
        ServerPlayer player = player(helper, "effects_hud");
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 1, true, true));
        EffectArrangement arrangement = new EffectArrangement();
        EffectSettings.Renderer hud = EffectSettings.DEFAULT.hud();
        check(arrangement.update(player.getActiveEffects(), player.tickCount, hud, WIDE, e -> true, 0), "effects are shown");
        List<MobEffectInstance> shown = arrangement.shown();
        check(shown.size() == 2, "the particle-free effect is hidden on the HUD, got " + shown.size());
        check(shown.get(0).getEffect().equals(MobEffects.MOVEMENT_SPEED), "non-ambient effects sort before ambient ones");
        check(shown.get(1).isAmbient(), "the beacon-style effect comes last");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void inventoryShowsParticleFreeEffects(GameTestHelper helper) {
        ServerPlayer player = player(helper, "effects_inv");
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
        EffectArrangement arrangement = new EffectArrangement();
        check(arrangement.update(player.getActiveEffects(), player.tickCount, EffectSettings.DEFAULT.inventory(), WIDE,
                e -> true, 0), "the pack shows hidden-particle effects beside screens");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void unchangedEffectsReuseTheArrangement(GameTestHelper helper) {
        ServerPlayer player = player(helper, "effects_cache");
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600));
        EffectArrangement arrangement = new EffectArrangement();
        EffectSettings.Renderer renderer = EffectSettings.DEFAULT.inventory();
        arrangement.update(player.getActiveEffects(), 100, renderer, WIDE, e -> true, 0);
        List<MobEffectInstance> first = arrangement.shown();
        // One tick later the duration fell by one and the age rose by one: same arrangement.
        MobEffectInstance regen = player.getEffect(MobEffects.REGENERATION);
        regen.tick(player, () -> { });
        arrangement.update(player.getActiveEffects(), 101, renderer, WIDE, e -> true, 0);
        check(arrangement.shown() == first, "a ticking effect must not rebuild the layout");
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600));
        arrangement.update(player.getActiveEffects(), 101, renderer, WIDE, e -> true, 0);
        check(arrangement.shown() != first && arrangement.shown().size() == 2, "a new effect rebuilds it");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void compactFallsBackToSmallWhenNarrow(GameTestHelper helper) {
        ServerPlayer player = player(helper, "effects_narrow");
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 600));
        EffectArrangement arrangement = new EffectArrangement();
        EffectGridLayout.Area narrow = new EffectGridLayout.Area(300, 40, 26, 166, true);
        check(arrangement.update(player.getActiveEffects(), 0, EffectSettings.DEFAULT.inventory(), narrow, e -> true, 0),
                "something fits");
        check(arrangement.type() == WidgetType.GUI_SMALL, "26 pixels only fit the small widget, got " + arrangement.type());
        check(!new EffectArrangement().update(player.getActiveEffects(), 0, EffectSettings.DEFAULT.inventory(),
                new EffectGridLayout.Area(300, 40, 10, 166, true), e -> true, 0), "nothing fits in 10 pixels");
        helper.succeed();
    }
}
