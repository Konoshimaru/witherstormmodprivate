/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

public abstract class SuperBeaconRecipe
implements Recipe<SuperBeaconBlockEntity> {
    protected final ResourceLocation id;
    protected final NonNullList<Ingredient> ingredients;
    protected final Condition condition;

    public SuperBeaconRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, Condition condition) {
        this.id = id;
        this.ingredients = ingredients;
        this.condition = condition;
    }

    public boolean matches(SuperBeaconBlockEntity block, Level level) {
        StackedContents contents = new StackedContents();
        int j = 0;
        int i = 0;
        while (true) {
            if (i >= block.m_6643_()) break;
            ItemStack item = block.m_8020_(i);
            if (item.m_41619_()) {
                i++;
                continue;
            }
            j++;
            contents.m_36468_(item, 1);
            i++;
        }
        return !(j != this.ingredients.size()) && (!(!contents.m_36475_(this, null)));
    }

    public ItemStack assemble(SuperBeaconBlockEntity entity, RegistryAccess access) {
        if (!this.isResummonEntity()) {
            return this.m_8043_(access).m_41777_();
        }
        return ItemStack.f_41583_;
    }

    public boolean m_8004_(int width, int height) {
        return true;
    }

    public ItemStack m_8042_() {
        return new ItemStack((ItemLike)WitherStormModBlocks.SUPER_BEACON.get());
    }

    public abstract boolean isResummonEntity();

    public @Nullable EntityType<?> getResummonEntity() {
        return null;
    }

    public @Nullable CompoundTag getResummonEntityNBT() {
        return null;
    }

    public NonNullList<Ingredient> m_7527_() {
        return (NonNullList<Ingredient>)(NonNullList)this.ingredients;
    }

    public ResourceLocation m_6423_() {
        return this.id;
    }

    public Condition getCondition() {
        return this.condition;
    }
}
