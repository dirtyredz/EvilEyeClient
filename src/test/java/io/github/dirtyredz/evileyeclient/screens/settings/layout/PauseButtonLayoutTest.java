package io.github.dirtyredz.evileyeclient.screens.settings.layout;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PauseButtonLayoutTest {
    @Test void usesActualBoundsAndFailsClosed(){
        var buttons=List.of(new SettingsLayout.Rect(60,40,200,160));
        var result=PauseButtonLayout.place(320,240,buttons).orElseThrow();
        assertTrue(PauseButtonLayout.safe(result,320,240,buttons));
        assertTrue(PauseButtonLayout.place(320,240,List.of(new SettingsLayout.Rect(0,0,320,240))).isEmpty());
        var compact=PauseButtonLayout.place(40,40,List.of()).orElseThrow();
        assertEquals(20,compact.width());
    }
}

