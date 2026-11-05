package io.github.dirtyredz.evileyeclient.hud.effects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageScreenPolicyTest {
    @Test
    void hidesEffectsOnSophisticatedDankAndEnderChestsScreens() {
        assertTrue(StorageScreenPolicy.hidesEffects("net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"));
        assertTrue(StorageScreenPolicy.hidesEffects("net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageScreen"));
        assertTrue(StorageScreenPolicy.hidesEffects("tfar.dankstorage.client.screens.DankStorageScreen"));
        assertTrue(StorageScreenPolicy.hidesEffects("shetiphian.enderchests.client.gui.GuiEnderChest"));
    }

    @Test
    void keepsEffectsOnVanillaAndOtherScreens() {
        assertFalse(StorageScreenPolicy.hidesEffects("net.minecraft.client.gui.screens.inventory.InventoryScreen"));
        assertFalse(StorageScreenPolicy.hidesEffects("net.minecraft.client.gui.screens.inventory.ContainerScreen"));
        assertFalse(StorageScreenPolicy.hidesEffects("mekanism.client.gui.GuiDigitalMiner"));
    }
}
