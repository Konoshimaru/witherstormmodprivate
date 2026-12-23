/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.item.crafting.ResummonSuperBeaconRecipe;
import nonamecrackers2.witherstormmod.common.item.crafting.SuperBeaconRecipe;
import org.jetbrains.annotations.Nullable;

public class ResummonSuperBeaconRecipe$Serializer
implements RecipeSerializer<ResummonSuperBeaconRecipe> {
    public ResummonSuperBeaconRecipe fromJson(ResourceLocation id, JsonObject object) {
        JsonArray array = GsonHelper.m_13933_(object, "ingredients");
        NonNullList<Ingredient> ingredients = (NonNullList<Ingredient>)(NonNullList)NonNullList.m_122779_();
        int i = 0;
        while (true) {
            if (i >= array.size()) break;
            ingredients.add(Ingredient.m_43917_(array.get(i)));
            i++;
        }
        String rawEntityId = GsonHelper.m_13906_(object, "entity");
        ResourceLocation entityId = new ResourceLocation(rawEntityId);
        EntityType<?> type = (EntityType<?>)(EntityType)(EntityType)ForgeRegistries.ENTITY_TYPES.getValue(entityId);
        if (type == null) {
            throw new JsonSyntaxException("Unknown entity of id '" + rawEntityId + "'");
        }
        CompoundTag tag = new CompoundTag();
        if (object.has("nbt")) {
            try {
                tag = TagParser.m_129359_(GsonHelper.m_13906_(object, "nbt"));
            }
            catch (CommandSyntaxException exception) {
                throw new JsonSyntaxException("Invalid nbt tag: " + exception.getMessage());
            }
        }
        return new ResummonSuperBeaconRecipe(id, ingredients, (EntityType)type, tag, SuperBeaconRecipe.Condition.fromJson(object, "condition"));
    }

    public @Nullable @Nullable ResummonSuperBeaconRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        NonNullList<Ingredient> ingredients = (NonNullList)buffer.m_236838_(NonNullList::m_182647_, ResummonSuperBeaconRecipe.Serializer::lambda$fromNetwork$0);
        EntityType<?> type = (EntityType<?>)(EntityType)(EntityType)buffer.readRegistryId();
        CompoundTag tag = buffer.m_130260_();
        SuperBeaconRecipe.Condition condition = (SuperBeaconRecipe.Condition)buffer.m_130066_(SuperBeaconRecipe.Condition.class);
        return new ResummonSuperBeaconRecipe(id, ingredients, (EntityType)type, tag, condition);
    }

    public void toNetwork(FriendlyByteBuf buffer, ResummonSuperBeaconRecipe recipe) {
        buffer.m_236828_(recipe.ingredients, ResummonSuperBeaconRecipe.Serializer::lambda$toNetwork$1);
        buffer.writeRegistryId(ForgeRegistries.ENTITY_TYPES, recipe.entity);
        buffer.m_130079_(recipe.nbt);
        buffer.m_130068_(recipe.getCondition());
    }
}
