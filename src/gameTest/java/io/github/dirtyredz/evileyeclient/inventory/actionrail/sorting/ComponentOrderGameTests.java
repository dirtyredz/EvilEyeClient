package io.github.dirtyredz.evileyeclient.inventory.actionrail.sorting;
import io.github.dirtyredz.evileyeclient.EvilEyeClient;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
@GameTestHolder(EvilEyeClient.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ComponentOrderGameTests {
    @GameTest(template="empty")
    public static void projectilePotionAndEnchantmentComponentFamilies(GameTestHelper helper) {
        var arrow=ChargedProjectiles.of(new ItemStack(Items.ARROW));
        var spectral=ChargedProjectiles.of(new ItemStack(Items.SPECTRAL_ARROW));
        helper.assertTrue(ComponentOrder.compare(arrow,spectral)<0,"projectile item identifiers compare");
        helper.assertTrue(ComponentOrder.compare(ChargedProjectiles.EMPTY,arrow)<0,"projectile count compares first");
        var enchantment=helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.UNBREAKING);
        var low=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);low.set(enchantment,1);
        var high=new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);high.set(enchantment,3);
        helper.assertTrue(ComponentOrder.compare(high.toImmutable(),low.toImmutable())<0,"enchantment score prefers stronger levels");
        helper.assertTrue(ComponentOrder.compare(new PotionContents(Potions.STRONG_SWIFTNESS),new PotionContents(Potions.SWIFTNESS))<0,"potion component score includes amplification");
        helper.succeed();
    }
}
