package com.enderio.core.client.gui.screen;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Test-only stand-in carrying Ender Core's class name, so the name-based screen match can be exercised. */
public abstract class EnderContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected EnderContainerScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
