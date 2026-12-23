/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.resources;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.JsonOps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.resources.taint.SingleBlockTaintRecipe;
import nonamecrackers2.witherstormmod.common.resources.taint.TagBasedTaintRecipe;
import nonamecrackers2.witherstormmod.common.resources.taint.TaintRecipe;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockTainting
extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private Map<ResourceLocation, TaintRecipe> recipes;

    public BlockTainting() {
        super(GSON, "tainting/block");
    }

    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, TaintRecipe> recipes = (Map<ResourceLocation, TaintRecipe>)(Map)Maps.newHashMap();
        Iterator var5 = files.entrySet().iterator();
        while (var5.hasNext()) {
            Map.Entry<ResourceLocation, JsonElement> entry = (Map.Entry<ResourceLocation, JsonElement>)(Map.Entry)(Map.Entry)var5.next();
            ResourceLocation id = (ResourceLocation)entry.getKey();
            try {
                JsonObject object = ((JsonElement)entry.getValue()).getAsJsonObject();
                MobEffect effect = null;
                if (object.has("potion_effect")) {
                    ResourceLocation rawEffectId = (ResourceLocation)ResourceLocation.m_135837_(GsonHelper.m_13906_(object, "potion_effect")).resultOrPartial(BlockTainting::lambda$apply$0).get();
                    effect = (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(rawEffectId);
                    if (effect == null) {
                        throw new JsonSyntaxException("Unknown effect with id '" + rawEffectId + "'");
                    }
                }
                BlockState replacement = (BlockState)BlockState.f_61039_.parse(JsonOps.INSTANCE, GsonHelper.m_13930_(object, "replacement")).resultOrPartial(BlockTainting::lambda$apply$1).get();
                List<Property<?>> properties = (List<Property<?>>)(List)Lists.newArrayList();
                if (object.has("properties_to_copy")) {
                    JsonArray propertiesToCopy = GsonHelper.m_13933_(object, "properties_to_copy");
                    Iterator var13 = propertiesToCopy.iterator();
                    while (true) {
                        if (!var13.hasNext()) break;
                        JsonElement element = (JsonElement)var13.next();
                        String propertyName = GsonHelper.m_13805_(element, "property_name");
                        boolean flag = true;
                        Iterator var17 = replacement.m_61147_().iterator();
                        while (var17.hasNext()) {
                            Property<?> property = (Property<?>)(Property)(Property)var17.next();
                            if (property.m_61708_().equals(propertyName)) {
                                if (properties.contains((Property)property)) {
                                    throw new IllegalStateException("Property is already specified: '" + propertyName + "'");
                                }
                                properties.add((Property)property);
                                flag = false;
                                break;
                            }
                        }
                        if (!flag) {
                            continue;
                        }
                        throw new JsonSyntaxException("Unknown property with name '" + propertyName + "'");
                    }
                }
                String blockEntry = GsonHelper.m_13906_(object, "block");
                if (blockEntry.startsWith("#")) {
                    TagKey<Block> tag = TagKey.m_203882_(Registries.f_256747_, (ResourceLocation)ResourceLocation.m_135837_(blockEntry.replace("#", "")).resultOrPartial(BlockTainting::lambda$apply$2).get());
                    recipes.put(id, new TagBasedTaintRecipe(tag, effect, replacement, properties));
                } else {
                    ResourceLocation blockId = (ResourceLocation)ResourceLocation.m_135837_(blockEntry).resultOrPartial(BlockTainting::lambda$apply$3).get();
                    if (!ForgeRegistries.BLOCKS.containsKey(blockId)) {
                        throw new JsonSyntaxException("Unknown block with id '" + blockEntry + "'");
                    }
                    Block block = (Block)ForgeRegistries.BLOCKS.getValue(blockId);
                    recipes.put(id, new SingleBlockTaintRecipe(block, effect, replacement, properties));
                }
            }
            catch (JsonSyntaxException | IllegalStateException e) {
                LOGGER.warn("Failed to read '" + id.toString() + "'", e);
            }
        }
        this.recipes = (Map)recipes.entrySet().stream().sorted(Map.Entry.comparingByValue().reversed()).collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public Map<ResourceLocation, TaintRecipe> getRecipes() {
        return (Map<ResourceLocation, TaintRecipe>)(Map)(Map)Objects.requireNonNull(this.recipes, "Recipes are not loaded");
    }
}
