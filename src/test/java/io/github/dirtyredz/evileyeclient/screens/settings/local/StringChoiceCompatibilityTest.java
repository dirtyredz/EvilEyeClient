package io.github.dirtyredz.evileyeclient.screens.settings.local;

import io.github.dirtyredz.evileyeclient.hud.ScreenCorner;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import io.github.dirtyredz.evileyeclient.config.StringChoice;
import io.github.dirtyredz.evileyeclient.hud.fps.FpsSettings;
import io.github.dirtyredz.evileyeclient.screens.settings.catalog.SpecCatalog;
import io.github.dirtyredz.evileyeclient.settings.TestConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StringChoiceCompatibilityTest {
    @Test void nativeEnumTomlLoadsWithoutCorrectionAndDraftApplyPublishesTypedChoice(){
        var old=CommentedConfig.inMemory();old.set("fps.corner",ScreenCorner.BOTTOM_RIGHT);
        var persisted=new TomlParser().parse(new TomlWriter().writeToString(old));
        var builder=new ModConfigSpec.Builder();builder.push("fps");
        var corner=StringChoice.define(builder,"corner",ScreenCorner.TOP_LEFT);builder.pop();
        var spec=builder.build();
        spec.correct(persisted);
        assertEquals("BOTTOM_RIGHT",persisted.get("fps.corner"));
        spec.acceptConfig(TestConfigs.loaded(persisted));
        assertEquals(ScreenCorner.BOTTOM_RIGHT,corner.get());
        var store=new LocalSettingsStore(spec,spec::afterReload);
        store.commit(store.snapshot().revision(),Map.of("fps.corner","TOP_RIGHT"),r->assertTrue(r.success()));
        assertEquals(ScreenCorner.TOP_RIGHT,corner.get());
        assertEquals("TOP_RIGHT",persisted.get("fps.corner"));
    }
    @Test void restrictedChoicesRejectValuesOutsideTheirDeclaredSubset(){
        var builder=new ModConfigSpec.Builder();
        StringChoice.define(builder,"corner",ScreenCorner.TOP_LEFT,List.of(ScreenCorner.TOP_LEFT,ScreenCorner.BOTTOM_LEFT));
        var descriptor=SpecCatalog.discover(builder.build()).getFirst();
        assertEquals(List.of("TOP_LEFT","BOTTOM_LEFT"),descriptor.choices());
        assertFalse(descriptor.validator().test("TOP_RIGHT"));
    }
}
