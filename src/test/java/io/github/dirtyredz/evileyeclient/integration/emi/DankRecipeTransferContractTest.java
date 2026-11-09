package io.github.dirtyredz.evileyeclient.integration.emi;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * DankRecipeTransfer recognises our EMI handler by this exact class name (see docs/GOTCHAS.md). EMI is compileOnly, so
 * the plugin cannot be loaded here; the source file and its nested class are checked instead.
 */
class DankRecipeTransferContractTest {
    private static final String HANDLER_NAME =
            "io.github.dirtyredz.evileyeclient.integration.emi.EquipmentEmiPlugin$Handler";

    @Test
    void equipmentHandlerKeepsTheNameDankRecipeTransferMatches() throws Exception {
        int split = HANDLER_NAME.indexOf('$');
        String outer = HANDLER_NAME.substring(0, split);
        String nested = HANDLER_NAME.substring(split + 1);
        Path source = Path.of("src/main/java", outer.replace('.', '/') + ".java");
        assertTrue(Files.exists(source), "outer class moved or renamed: " + source);
        String text = Files.readString(source);
        assertTrue(text.contains("class " + nested + " "), "nested class " + nested + " renamed or moved out of the plugin");
        assertTrue(text.contains("package " + outer.substring(0, outer.lastIndexOf('.')) + ";"), "package changed");
    }
}
