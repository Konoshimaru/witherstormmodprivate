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

public class WitherStormPlayDeadTrigger$Instance
extends AbstractCriterionTriggerInstance {
    private final ContextAwarePredicate entity;

    public WitherStormPlayDeadTrigger$Instance(ResourceLocation id, ContextAwarePredicate player, ContextAwarePredicate entity) {
        super(id, player);
        this.entity = entity;
    }

    public boolean matches(LootContext context) {
        return this.entity.m_285831_(context);
    }

    public JsonObject m_7683_(SerializationContext serializer) {
        JsonObject object = super.m_7683_(serializer);
        object.add("entity", (JsonElement)this.entity.m_286026_(serializer));
        return object;
    }
}
