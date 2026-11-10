package io.github.dirtyredz.evileyeclient.integration.storage.sophisticated;

import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SettingsReturnPolicy.Origin;
import io.github.dirtyredz.evileyeclient.integration.storage.sophisticated.SettingsReturnPolicy.Verdict;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsReturnPolicyTest {
    private final UUID id = UUID.randomUUID();

    @Test void nativeBackpackOpeningOverTheSettingsScreenIsSwapped() {
        assertEquals(Verdict.SWAP, SettingsReturnPolicy.decide(Origin.CURRENT_SCREEN, true, true, id, id));
    }

    @Test void anOpeningWithNoSettingsExitIsLeftAlone() {
        assertEquals(Verdict.NOT_RETURNING, SettingsReturnPolicy.decide(Origin.NONE, true, true, null, id));
    }

    @Test void aSettingsScreenAlreadyClosedIsReportedNotSwapped() {
        assertEquals(Verdict.CLOSED_BEFORE_OPENING, SettingsReturnPolicy.decide(Origin.CLOSED_EARLIER, true, true, id, id));
    }

    @Test void onlyTheExactNativeScreenAndMenuOfTheSameBackpackAreSwapped() {
        assertEquals(Verdict.NOT_A_BACKPACK_SCREEN, SettingsReturnPolicy.decide(Origin.CURRENT_SCREEN, false, false, id, null));
        assertEquals(Verdict.MENU_CLASS, SettingsReturnPolicy.decide(Origin.CURRENT_SCREEN, true, false, id, id));
        assertEquals(Verdict.CONTENTS_MISMATCH, SettingsReturnPolicy.decide(Origin.CURRENT_SCREEN, true, true, id, UUID.randomUUID()));
        assertEquals(Verdict.CONTENTS_MISMATCH, SettingsReturnPolicy.decide(Origin.CURRENT_SCREEN, true, true, null, null));
    }
}
