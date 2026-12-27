/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeSerializers;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.builder.SuperBeaconRecipeBuilder;

public class ResummonSuperBeaconRecipeBuilder$Result
extends SuperBeaconRecipeBuilder.Result {
    private final EntityType<?> entity;
    private final CompoundTag nbt;

    public ResummonSuperBeaconRecipeBuilder$Result(ResourceLocation id, SuperBeaconRecipe.Condition condition, EntityType<?> entity, CompoundTag nbt, String group, List<Ingredient> ingredients) {
        super(id, condition, group, ingredients);
        this.entity = entity;
        this.nbt = nbt;
    }

    public void m_7917_(JsonObject object) {
        super.m_7917_(object);
        object.addProperty("entity", (String)ForgeRegistries.ENTITY_TYPES.getKey((EntityType)this.entity).toString());
        if (!this.nbt.m_128456_()) {
            object.addProperty("nbt", (String)this.nbt.toString());
        }
    }

    public RecipeSerializer<?> m_6637_() {
        return (RecipeSerializer<?>)(RecipeSerializer)(RecipeSerializer)WitherStormModRecipeSerializers.RESUMMON_SUPER_BEACON.get();
    }
}
