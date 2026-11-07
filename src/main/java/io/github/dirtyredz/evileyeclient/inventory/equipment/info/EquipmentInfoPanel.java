package io.github.dirtyredz.evileyeclient.inventory.equipment.info;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.EquipmentLayout.Rect;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.EquipmentPanelPainter;
import io.github.dirtyredz.evileyeclient.inventory.equipment.paint.PanelTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Registry-driven attributes and every active MobEffect, including mods and effects hidden from the HUD, in two
 * independently scrolling columns (wheel over a column, or drag its scrollbar). Offsets survive live list changes and
 * resizes, re-clamped on every refresh; drawing and tooltips are clipped to each column's viewport.
 */
public final class EquipmentInfoPanel {
    private List<String> attributes = List.of();
    private List<MobEffectInstance> effects = List.of();
    private final int[] offsets = new int[2];
    /** Column being dragged by its scrollbar (0 attributes, 1 effects) or -1, and the grab point inside the thumb. */
    private int dragging = -1;
    private int grab;

    public void refresh(Player player) {
        List<String> next = new ArrayList<>();
        next.add("Health: " + EquipmentInfoFormat.attribute(player.getHealth()) + " / " + EquipmentInfoFormat.attribute(player.getMaxHealth()));
        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder -> {
            if (player.getAttributes().hasAttribute(holder)) next.add(Component.translatable(holder.value().getDescriptionId()).getString()
                    + ": " + EquipmentInfoFormat.attribute(player.getAttributeValue(holder)));
        });
        attributes = List.copyOf(next);
        // Stable registry order: countdowns never reorder the list beneath the pointer.
        effects = player.getActiveEffects().stream().sorted(Comparator.comparing(
                e -> BuiltInRegistries.MOB_EFFECT.getKey(e.getEffect().value()).toString())).toList();
    }

    private int count(boolean effects) {
        return effects ? this.effects.size() : attributes.size();
    }

    private int offset(EquipmentInfoLayout layout, boolean effects) {
        int column = effects ? 1 : 0;
        offsets[column] = layout.clamp(offsets[column], count(effects), effects);
        return offsets[column];
    }

    public void render(GuiGraphics g, Font font, PanelTheme theme, int left, int top, int width, int height) {
        var layout = new EquipmentInfoLayout(width, height);
        g.drawString(font, "Attributes", left + 8, top + 38, theme.heading(), false);
        g.drawString(font, "Active effects", left + layout.viewport(true).x(), top + 38, theme.heading(), false);
        for (boolean column : new boolean[]{false, true}) {
            Rect view = layout.viewport(column).offset(left, top);
            int offset = offset(layout, column);
            int[] range = layout.visible(count(column), column, offset);
            g.enableScissor(view.x(), view.y(), view.right(), view.bottom());
            for (int i = range[0]; i < range[1]; i++) {
                Rect r = layout.row(i, column, offset).offset(left, top);
                if (column) {
                    drawEffect(g, font, effects.get(i), r);
                } else {
                    g.drawString(font, font.plainSubstrByWidth(attributes.get(i), r.width()), r.x(), r.y(), 0xffe4eceb, false);
                }
            }
            g.disableScissor();
            Rect track = layout.track(count(column), column);
            if (track != null) {
                EquipmentPanelPainter.scrollbar(g, theme, track.offset(left, top), layout.thumb(count(column), column, offset).offset(left, top));
            }
        }
        if (effects.isEmpty()) {
            g.drawString(font, "No active effects", left + layout.viewport(true).x(), top + EquipmentInfoLayout.CONTENT_TOP, 0xffa0b9b5, false);
        }
        g.drawString(font, "Client-known values", left + 8, top + height - 19, 0xffa0b9b5, false);
    }

    private static void drawEffect(GuiGraphics g, Font font, MobEffectInstance effect, Rect r) {
        g.blit(r.x(), r.y() + 2, 0, 18, 18, Minecraft.getInstance().getMobEffectTextures().get(effect.getEffect()));
        String level = " " + (effect.getAmplifier() + 1);
        String name = font.plainSubstrByWidth(effect.getEffect().value().getDisplayName().getString(), r.width() - 24 - font.width(level));
        g.drawString(font, name + level, r.x() + 24, r.y() + 2, 0xffe4eceb, false);
        g.drawString(font, EquipmentInfoFormat.duration(effect.getDuration()), r.x() + 24, r.y() + 12, 0xffb1eee1, false);
    }

    public void tooltip(GuiGraphics g, Font font, int left, int top, int width, int height, int mx, int my) {
        if (dragging >= 0) {
            return;
        }
        var layout = new EquipmentInfoLayout(width, height);
        int index = layout.hit(mx - left, my - top, false, offset(layout, false), attributes.size());
        if (index >= 0) {
            g.renderTooltip(font, Component.literal(attributes.get(index)), mx, my);
        }
        index = layout.hit(mx - left, my - top, true, offset(layout, true), effects.size());
        if (index >= 0) {
            var effect = effects.get(index);
            g.renderTooltip(font, Component.literal(EquipmentInfoFormat.effect(
                    effect.getEffect().value().getDisplayName().getString(), effect.getAmplifier(), effect.getDuration())), mx, my);
        }
    }

    /** Wheel over a column scrolls it; true when the wheel landed on a column. */
    public boolean mouseScrolled(int left, int top, int width, int height, double mx, double my, double delta) {
        var layout = new EquipmentInfoLayout(width, height);
        for (boolean column : new boolean[]{false, true}) {
            if (layout.viewport(column).offset(left, top).contains(mx, my)) {
                offsets[column ? 1 : 0] = layout.wheel(offset(layout, column), delta, count(column), column);
                return true;
            }
        }
        return false;
    }

    /** A press on a scrollbar starts a drag (a press on the track jumps the thumb there); true when consumed. */
    public boolean mouseClicked(int left, int top, int width, int height, double mx, double my) {
        var layout = new EquipmentInfoLayout(width, height);
        for (boolean column : new boolean[]{false, true}) {
            Rect track = layout.track(count(column), column);
            if (track == null || !track.offset(left, top).contains(mx, my)) {
                continue;
            }
            Rect thumb = layout.thumb(count(column), column, offset(layout, column)).offset(left, top);
            dragging = column ? 1 : 0;
            grab = thumb.contains(mx, my) ? (int) my - thumb.y() : thumb.height() / 2;
            mouseDragged(left, top, width, height, my);
            return true;
        }
        return false;
    }

    /** Moves the dragged thumb; true while a drag is active. */
    public boolean mouseDragged(int left, int top, int width, int height, double my) {
        if (dragging < 0) {
            return false;
        }
        boolean column = dragging == 1;
        var layout = new EquipmentInfoLayout(width, height);
        offsets[dragging] = layout.offsetForThumb((int) my - top - grab, count(column), column);
        return true;
    }

    /** Ends a drag; true when one was active. */
    public boolean mouseReleased() {
        boolean was = dragging >= 0;
        dragging = -1;
        return was;
    }
}
