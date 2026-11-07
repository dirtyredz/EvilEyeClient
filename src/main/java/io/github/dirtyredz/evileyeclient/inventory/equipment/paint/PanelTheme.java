package io.github.dirtyredz.evileyeclient.inventory.equipment.paint;

import io.github.dirtyredz.evileyeclient.inventory.equipment.layout.PanelTab;

/**
 * The equipment panel's palette, chosen once per panel screen from what it shows: the default teal, or red while the
 * Trash Can is open. Everything the panel paints itself reads it (frame, strip tabs, headings, scrollbars, the action
 * button); slot art and items keep their own colours. Immutable values, no global state: leaving the trash builds the
 * next screen with {@link #DEFAULT} again. Pure.
 *
 * @param panel       panel and selected-tab fill
 * @param border      frame and tab border
 * @param borderHover border of a hovered tab or button
 * @param tabIdle     fill of an unselected tab
 * @param heading     heading text
 * @param track       scrollbar track
 */
public record PanelTheme(int panel, int border, int borderHover, int tabIdle, int heading, int track) {
    public static final PanelTheme DEFAULT = new PanelTheme(0xf01b2428, 0xff8bc7bd, 0xffd2fff4, 0xf0121b1f, 0xffb1eee1, 0xff101618);
    public static final PanelTheme TRASH = new PanelTheme(0xf02a1416, 0xffd0605a, 0xffffc9c4, 0xf01f0e10, 0xfff0b4ae, 0xff1a0a0b);

    /** The palette for a panel screen showing {@code tab}. */
    public static PanelTheme of(PanelTab tab) {
        return tab == PanelTab.TRASH ? TRASH : DEFAULT;
    }
}
