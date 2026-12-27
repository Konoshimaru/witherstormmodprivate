/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;

public class CuredSickenedMobTrigger$Instance
extends AbstractCriterionTriggerInstance {
    private final ContextAwarePredicate sickened;
    private final ContextAwarePredicate conversion;

    public CuredSickenedMobTrigger$Instance(ResourceLocation id, ContextAwarePredicate player, ContextAwarePredicate sickened, ContextAwarePredicate conversion) {
        super(id, player);
        this.sickened = sickened;
        this.conversion = conversion;
    }

    public boolean matches(LootContext sickened, LootContext conversion) {
        if (!this.sickened.m_285831_(sickened)) {
            return false;
        }
        return this.conversion.m_285831_(conversion);
    }

    public JsonObject m_7683_(SerializationContext serializer) {
        JsonObject object = super.m_7683_(serializer);
        object.add("sickened", (JsonElement)this.sickened.m_286026_(serializer));
        object.add("conversion", (JsonElement)this.sickened.m_286026_(serializer));
        return object;
    }
}
