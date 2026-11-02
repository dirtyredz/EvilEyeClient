package io.github.dirtyredz.evileyeclient.hud.pickup;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PickupPresentationPolicyTest {
    @Test void generationInvalidatesPresentationWithoutChangingCountsOrLifetime(){
        var log=new PickupLog();log.add("stone","visual",3,80,10);log.tick(true);
        var entry=log.entries().getFirst();entry.cache("old text",40);
        var policy=new PickupPresentationPolicy();policy.refresh(1,log.entries());
        assertNull(entry.cachedText());assertEquals(3,entry.amount());assertEquals(79,entry.remainingTicks());
        entry.cache("fresh",20);policy.refresh(1,log.entries());assertEquals("fresh",entry.cachedText());
        policy.refresh(2,log.entries());assertNull(entry.cachedText());assertEquals(79,entry.remainingTicks());
    }
}

