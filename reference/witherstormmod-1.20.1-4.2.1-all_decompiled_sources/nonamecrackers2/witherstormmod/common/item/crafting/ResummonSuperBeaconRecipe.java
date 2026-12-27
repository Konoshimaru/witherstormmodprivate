/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import org.jetbrains.annotations.Nullable;

public class ResummonSuperBeaconRecipe
extends SuperBeaconRecipe {
    private final EntityType<?> entity;
    private final CompoundTag nbt;
    @Nullable
    public @Nullable LivingEntity toRender;

    public ResummonSuperBeaconRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, EntityType<?> entity, CompoundTag nbt, SuperBeaconRecipe.Condition condition) {
        super(id, ingredients, condition);
        this.entity = entity;
        this.nbt = nbt;
    }

    public ItemStack m_8043_(RegistryAccess access) {
        return ItemStack.f_41583_;
    }

    public RecipeType<?> m_6671_() {
        return (RecipeType<?>)(RecipeType)(RecipeType)WitherStormModRecipeTypes.SUPER_BEACON_RESUMMON.get();
    }

    public boolean isResummonEntity() {
        return true;
    }

    public EntityType<?> getResummonEntity() {
        return (EntityType<?>)(EntityType)this.entity;
    }

    public CompoundTag getResummonEntityNBT() {
        return this.nbt;
    }

    public RecipeSerializer<?> m_7707_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.RESUMMON_SUPER_BEACON.get();
    }
}
