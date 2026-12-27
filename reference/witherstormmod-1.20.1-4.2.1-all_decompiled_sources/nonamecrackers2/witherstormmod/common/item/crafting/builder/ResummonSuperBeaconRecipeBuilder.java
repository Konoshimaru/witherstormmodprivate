/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting.builder;

import java.util.function.Consumer;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.builder.SuperBeaconRecipeBuilder;

public class ResummonSuperBeaconRecipeBuilder
extends SuperBeaconRecipeBuilder {
    private final EntityType<?> entity;
    private final CompoundTag nbt;

    public ResummonSuperBeaconRecipeBuilder(SuperBeaconRecipe.Condition condition, EntityType<?> entity, CompoundTag tag) {
        super(condition);
        this.entity = entity;
        this.nbt = tag;
    }

    public Item m_142372_() {
        return null;
    }

    public void m_126140_(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        consumer.accept(new Result(id, this.condition, (EntityType)this.entity, this.nbt, this.group == null ? "" : this.group, this.ingredients));
    }

    public void m_176498_(Consumer<FinishedRecipe> consumer) {
        this.m_126140_(consumer, (ResourceLocation)ResummonSuperBeaconRecipeBuilder.defaultRecipeId((EntityType<?>)(EntityType)(EntityType)this.entity));
    }

    public void m_176500_(Consumer<FinishedRecipe> consumer, String string) {
        ResourceLocation id = ResummonSuperBeaconRecipeBuilder.defaultRecipeId((EntityType<?>)(EntityType)(EntityType)this.entity);
        ResourceLocation newId = new ResourceLocation(id.m_135827_(), string);
        if (id.equals(newId)) {
            throw new IllegalStateException("Recipe " + string + " should remove its 'save' argument as it is equal to the default one");
        }
        this.m_126140_(consumer, newId);
    }

    private static ResourceLocation defaultRecipeId(EntityType<?> type) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey((EntityType)type);
        return new ResourceLocation(id.m_135827_(), "summon_" + id.m_135815_());
    }
}
