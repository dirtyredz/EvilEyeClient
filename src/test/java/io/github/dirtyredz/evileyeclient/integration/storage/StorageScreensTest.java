package io.github.dirtyredz.evileyeclient.integration.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which screens count as Sophisticated's, including subclasses such as the embedded backpack tab. */
class StorageScreensTest {
    @Test
    void namesMatchByPrefix() {
        assertTrue(StorageScreens.isSophisticated("net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen"));
        assertFalse(StorageScreens.isSophisticated("io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.EmbeddedBackpackScreen"));
    }

    @Test
    void unrelatedClassesDoNotMatch() {
        assertFalse(StorageScreens.isSophisticated(String.class));
        assertFalse(StorageScreens.isSophisticated(Object.class));
    }

    /** Defined under Sophisticated's package prefix so a subclass outside it can prove the superclass walk. */
    @Test
    void subclassesOfSophisticatedScreensMatch() throws Exception {
        Class<?> base = Class.forName("net.p3pp3rf1y.sophisticatedtest.FakeScreen");
        assertTrue(StorageScreens.isSophisticated(base));
        assertTrue(StorageScreens.isSophisticated(Subclass.class), "the walk reaches the Sophisticated superclass");
    }

    static class Subclass extends net.p3pp3rf1y.sophisticatedtest.FakeScreen {
    }
}
