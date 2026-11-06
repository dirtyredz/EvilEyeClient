package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;
import org.junit.jupiter.api.Test;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.saveddata.maps.MapId;
import static org.junit.jupiter.api.Assertions.*;
class ComponentOrderTest {
    @Test void supportedScalarAndTextFamilies() {
        assertTrue(ComponentOrder.compare(new MapItemColor(1),new MapItemColor(2))<0);
        assertTrue(ComponentOrder.compare(new DyedItemColor(3,true),new DyedItemColor(4,false))<0);
        assertTrue(ComponentOrder.compare(new MapId(1),new MapId(2))<0);
        assertTrue(ComponentOrder.compare(Component.literal("a"),Component.literal("b"))<0);
        assertEquals(0,ComponentOrder.compare(new Object(),new Object()));
        assertTrue(ComponentOrder.compare(3,4)<0);
    }
    @Test void nbtUsesTypedRecursiveComparisonRatherThanSerializedText() {
        CompoundTag a=new CompoundTag(), b=new CompoundTag();a.putInt("n",2);b.putInt("n",10);
        assertTrue(ComponentOrder.compare(CustomData.of(a),CustomData.of(b))<0);
        assertEquals(0,ComponentOrder.nbt(IntTag.valueOf(2),LongTag.valueOf(2)));
        assertTrue(ComponentOrder.nbt(new IntArrayTag(new int[]{1,2}),new IntArrayTag(new int[]{1,3}))<0);
        assertTrue(ComponentOrder.nbt(StringTag.valueOf("a"),StringTag.valueOf("b"))<0);
    }
}
