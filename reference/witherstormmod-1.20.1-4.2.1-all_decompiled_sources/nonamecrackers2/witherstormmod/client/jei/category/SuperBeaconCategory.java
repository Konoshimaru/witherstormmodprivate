/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.jei.category;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.library.gui.ingredients.RecipeSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.Ingredient;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;

public abstract class SuperBeaconCategory<T extends SuperBeaconRecipe>
implements IRecipeCategory<T> {
    protected static final ResourceLocation SLOT = new ResourceLocation("witherstormmod", "textures/gui/jei/slot.png");
    private final IDrawable background;

    protected SuperBeaconCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(180, 120);
    }

    public IDrawable getBackground() {
        return this.background;
    }

    public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = (List<Ingredient>)(List)recipe.m_7527_();
        int totalSize = ingredients.size();
        float angleOffset = 360f / (float)totalSize;
        int halfWidth = this.getWidth() / 2;
        int halfHeight = this.getHeight() / 2;
        if (recipe.getCondition() != SuperBeaconRecipe.Condition.NONE) {
            halfHeight += -5;
        }
        for (int i = 0; i < totalSize; i++) {
            float angle = angleOffset * (float)i;
            float x = Mth.m_14089_(angle * 0.017453292f) * 40f + (float)halfWidth - 8f;
            float y = Mth.m_14031_(angle * 0.017453292f) * 40f + (float)halfHeight - 8f;
            Ingredient ingredient = (Ingredient)ingredients.get(i);
            builder.addSlot(RecipeIngredientRole.INPUT, (int)x, (int)y).addIngredients(ingredient);
        }
        Minecraft mc = Minecraft.m_91087_();
        this.addResult(builder, recipe, focuses, halfWidth, halfHeight, (RegistryAccess)mc.f_91073_.m_9598_());
    }

    protected abstract void addResult(IRecipeLayoutBuilder var1, T var2, IFocusGroup var3, int var4, int var5, RegistryAccess var6);

    public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics stack, double mouseX, double mouseY) {
        String desc = recipe.getCondition().getDescription();
        if (desc != null) {
            Minecraft mc = Minecraft.m_91087_();
            Objects.requireNonNull(mc.f_91062_);
            stack.m_280653_(mc.f_91062_, (Component)Component.m_237115_(desc), this.getWidth() / 2, this.getHeight() - 9 - 1, -1);
        }
        Iterator var9 = recipeSlotsView.getSlotViews().iterator();
        while (true) {
            if (!var9.hasNext()) break;
            IRecipeSlotView slotView = (IRecipeSlotView)var9.next();
            if (!(slotView instanceof RecipeSlot)) {
                continue;
            }
            RecipeSlot slot = (RecipeSlot)slotView;
            int x = slot.getRect().m_110085_();
            int y = slot.getRect().m_110086_();
            stack.m_280398_(SLOT, x - 1, y - 1, 0, 0f, 0f, 18, 18, 256, 256);
        }
    }
}
