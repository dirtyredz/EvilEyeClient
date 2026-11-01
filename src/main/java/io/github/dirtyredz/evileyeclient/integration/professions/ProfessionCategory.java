package io.github.dirtyredz.evileyeclient.integration.professions;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/** Villager on the left, workstation slot on the right, profession name on top. */
public final class ProfessionCategory implements IRecipeCategory<ProfessionRecipe> {
    private static final int WIDTH = 122;
    private static final int HEIGHT = 64;
    private static final int SLOT_X = 90;
    private static final int SLOT_Y = 28;

    private final IDrawable icon;

    public ProfessionCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.EMERALD));
    }

    @Override
    public RecipeType<ProfessionRecipe> getRecipeType() {
        return ProfessionsJeiPlugin.TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("evileye_client.professions.title");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ProfessionRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, SLOT_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStacks(recipe.workstations());
    }

    @Override
    public void draw(ProfessionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, recipe.display(), 2, 2, 0xFF404040, false);
        Villager villager = VillagerRenderCache.get(recipe.profession());
        if (villager != null) {
            renderVillager(graphics, 40, HEIGHT - 4, 24.0F, 40 - mouseX, 26 - mouseY, villager);
        }
    }

    private static void renderVillager(GuiGraphics graphics, int x, int y, float scale, double dx, double dy, Villager villager) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate((float) x, (float) y, 50.0F);
        pose.scale(scale, scale, scale);
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        float yaw = (float) (-(dx / 40.0)) * 20.0F;
        villager.yBodyRot = yaw;
        villager.setYRot(yaw);
        villager.yHeadRot = yaw;
        villager.yHeadRotO = yaw;
        villager.setXRot((float) (-(dy / 5.0)));
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.overrideCameraOrientation(new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F));
        dispatcher.setRenderShadow(false);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> dispatcher.render(villager, 0.0, 0.0, 0.0, 0.0F, 1.0F, pose, buffers, 15728880));
        buffers.endBatch();
        dispatcher.setRenderShadow(true);
        pose.popPose();
    }
}
