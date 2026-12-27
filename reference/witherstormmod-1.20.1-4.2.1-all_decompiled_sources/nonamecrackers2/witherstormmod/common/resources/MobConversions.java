/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.resources;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.resources.taint.MobConversion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobConversions
extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    private static final Logger LOGGER = LogManager.getLogger();
    @Nullable
    private Map<ResourceLocation, MobConversion> mobConversions;

    public MobConversions() {
        super(GSON, "tainting/entity");
    }

    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, MobConversion> conversions = (Map<ResourceLocation, MobConversion>)(Map)Maps.newHashMap();
        Iterator var5 = files.entrySet().iterator();
        while (var5.hasNext()) {
            Map.Entry<ResourceLocation, JsonElement> entry = (Map.Entry<ResourceLocation, JsonElement>)(Map.Entry)(Map.Entry)var5.next();
            ResourceLocation id = (ResourceLocation)entry.getKey();
            try {
                JsonObject obj = ((JsonElement)entry.getValue()).getAsJsonObject();
                EntityType<?> from = (EntityType<?>)(EntityType)MobConversions.parseEntityType(GsonHelper.m_13906_(obj, "from"));
                if (conversions.values().stream().anyMatch(MobConversions::lambda$apply$0 /* captured: from */)) {
                    LOGGER.warn("Duplicate mob conversion detected: {} has been registered multiple times", (EntityType)from);
                }
                EntityType<?> to = (EntityType<?>)(EntityType)MobConversions.parseEntityType(GsonHelper.m_13906_(obj, "to"));
                boolean canBeConvertedFromWitherSickness = GsonHelper.m_13912_(obj, "convert_from_sickness");
                conversions.put(id, new MobConversion((EntityType)from, (EntityType)to, canBeConvertedFromWitherSickness));
            }
            catch (JsonSyntaxException | IllegalStateException e) {
                LOGGER.warn("Failed to read '" + id.toString() + "'", e);
            }
        }
        this.mobConversions = (Map<ResourceLocation, MobConversion>)(Map)ImmutableMap.copyOf(conversions);
    }

    private static EntityType<?> parseEntityType(String rawId) throws JsonSyntaxException {
        ResourceLocation id = ResourceLocation.m_135820_(rawId);
        if (id == null) {
            throw new JsonSyntaxException("Not a valid id: '" + rawId + "'");
        }
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
            throw new JsonSyntaxException("Unknown entity with id '" + rawId + "'");
        }
        return (EntityType<?>)(EntityType)(EntityType)ForgeRegistries.ENTITY_TYPES.getValue(id);
    }

    public Map<ResourceLocation, MobConversion> getConversions() {
        return (Map<ResourceLocation, MobConversion>)(Map)(Map)Objects.requireNonNull(this.mobConversions, "Mob conversions are not loaded");
    }
}
