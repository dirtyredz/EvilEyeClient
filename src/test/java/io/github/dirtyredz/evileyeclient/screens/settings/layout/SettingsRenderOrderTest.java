package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

/** Screen cannot be instantiated headlessly; guard the exact late-blur regression at its composition seam. */
class SettingsRenderOrderTest {
    @Test void backgroundPrecedesOwnedContentAndNoLateScreenRenderRemains() throws Exception {
        String source=Files.readString(Path.of("src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/EvilEyeSettingsScreen.java"));
        String render=source.substring(source.indexOf("@Override public void render("),source.indexOf("@Override public boolean mouseScrolled("));
        assertTrue(render.indexOf("super.renderBackground(")<render.indexOf("g.fill("));
        assertTrue(render.indexOf("super.renderBackground(")<render.indexOf("g.drawString("));
        assertTrue(render.indexOf("super.renderBackground(")<render.indexOf("widget.render("));
        assertFalse(render.contains("super.render("));
    }
}
