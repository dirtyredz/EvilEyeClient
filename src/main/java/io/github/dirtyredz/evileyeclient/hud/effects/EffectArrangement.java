package io.github.dirtyredz.evileyeclient.hud.effects;

import io.github.dirtyredz.evileyeclient.config.ClientConfig;
import io.github.dirtyredz.evileyeclient.hud.effects.EffectSettings.Renderer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * The effects a placement shows, in display order, and where each widget goes. Rebuilt only when the
 * effect set, the area or the settings change (Stylish Effects re-filtered, re-sorted and re-laid-out
 * every frame and tick). Durations tick down together, so "duration plus age" stays constant for an
 * unchanged effect and jumps when one is refreshed; that and the effect's identity form the signature.
 */
public final class EffectArrangement {
    private long signature = Long.MIN_VALUE;
    private List<MobEffectInstance> shown = List.of();
    private WidgetType type = WidgetType.NONE;
    private EffectGridLayout.Result layout;

    /**
     * Updates the arrangement if anything relevant changed.
     *
     * @param effects    the player's active effects
     * @param age        the player's tick count
     * @param renderer   placement settings
     * @param area       room available
     * @param visible    per-effect visibility (NeoForge's GUI or inventory rule)
     * @param areaSalt   extra identity (for example the screen), mixed into the signature
     * @return whether anything is shown
     */
    public boolean update(Collection<MobEffectInstance> effects, int age, Renderer renderer,
                          EffectGridLayout.Area area, Predicate<MobEffectInstance> visible, int areaSalt) {
        long next = signature(effects, age, area, areaSalt);
        if (next == signature) {
            return !shown.isEmpty() && type != WidgetType.NONE;
        }
        signature = next;
        List<MobEffectInstance> list = new ArrayList<>(effects.size());
        for (MobEffectInstance effect : effects) {
            if (effect.isInfiniteDuration() && renderer.hideInfinite()) {
                continue;
            }
            if (!effect.showIcon() && renderer.respectHideParticles()) {
                continue;
            }
            if (visible.test(effect)) {
                list.add(effect);
            }
        }
        list.sort(null);
        shown = List.copyOf(list);
        type = WidgetType.NONE;
        layout = null;
        if (shown.isEmpty()) {
            return false;
        }
        WidgetType candidate = renderer.type();
        while (candidate != WidgetType.NONE) {
            EffectSettings.WidgetStyle style = style(candidate);
            boolean[] beneficial = new boolean[shown.size()];
            for (int i = 0; i < beneficial.length; i++) {
                beneficial[i] = shown.get(i).getEffect().value().isBeneficial();
            }
            EffectGridLayout.Result result = EffectGridLayout.layout(candidate, renderer.scale(), area, renderer.maxColumns(),
                    renderer.maxRows(), renderer.spaceX(), renderer.spaceY(), 1, beneficial, style.separateEffects());
            if (result.fits() || !renderer.allowFallback()) {
                type = candidate;
                layout = result;
                break;
            }
            candidate = candidate.fallback();
        }
        return type != WidgetType.NONE;
    }

    public List<MobEffectInstance> shown() {
        return shown;
    }

    public WidgetType type() {
        return type;
    }

    public EffectGridLayout.Result layout() {
        return layout;
    }

    /** Forces a rebuild on the next update. */
    public void invalidate() {
        signature = Long.MIN_VALUE;
    }

    static EffectSettings.WidgetStyle style(WidgetType type) {
        EffectSettings settings = ClientConfig.effects();
        return type == WidgetType.GUI_SMALL ? settings.small() : settings.compact();
    }

    private static long signature(Collection<MobEffectInstance> effects, int age, EffectGridLayout.Area area, int salt) {
        long sum = 0;
        for (MobEffectInstance effect : effects) {
            long h = System.identityHashCode(effect.getEffect().value());
            h = h * 31 + effect.getAmplifier();
            h = h * 31 + (effect.isAmbient() ? 1 : 0);
            h = h * 31 + (effect.showIcon() ? 1 : 0);
            h = h * 31 + (effect.isInfiniteDuration() ? 1 : effect.getDuration() > 32147 ? 2 : 0);
            h = h * 31 + (effect.isInfiniteDuration() ? 0 : effect.getDuration() + age);
            sum += mix(h);
        }
        long h = sum * 31 + effects.size();
        h = h * 31 + area.hashCode();
        h = h * 31 + salt;
        h = h * 31 + ClientConfig.generation();
        return h == Long.MIN_VALUE ? 0 : h;
    }

    private static long mix(long value) {
        value ^= value >>> 33;
        value *= 0xff51afd7ed558ccdL;
        value ^= value >>> 33;
        return value;
    }
}
