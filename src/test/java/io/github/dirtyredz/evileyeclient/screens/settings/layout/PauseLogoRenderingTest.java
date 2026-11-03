package io.github.dirtyredz.evileyeclient.screens.settings.layout;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** Headless guard for the flat-square regression; the owner verifies the active pack's sprite. */
class PauseLogoRenderingTest {
    @Test void pauseLogoUsesVanillaButtonFrameBeforeItsIcon() throws Exception {
        String source=Files.readString(Path.of("src/main/java/io/github/dirtyredz/evileyeclient/screens/settings/widgets/LogoButton.java"));
        assertTrue(source.contains("extends Button"));
        assertTrue(source.indexOf("super.renderWidget(")>=0);
        assertTrue(source.indexOf("super.renderWidget(") < source.indexOf("g.blit("));
        assertFalse(source.contains("g.fill("));
    }
}
