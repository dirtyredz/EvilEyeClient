package io.github.dirtyredz.evileyeclient.inventory.gestures;

import java.util.List;

/** The live menu as {@link WheelMover} sees it. Slots are addressed by their position in {@link #slots()}. */
public interface WheelBoard {
    /** A fresh snapshot of every slot; read again after clicks because the menu changes under them. */
    List<SlotFacts> slots();

    Cursor cursor();

    /** Issue one vanilla click on the slot at {@code position}. */
    void click(int position, Click click);
}
