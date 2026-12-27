/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

@Deprecated
public class EscapeWitherStormTrigger
extends SimpleCriterionTrigger<EscapeWitherStormTrigger.Instance> {
    private static final ResourceLocation ID = new ResourceLocation("witherstormmod", "escape_wither_storm");

    public ResourceLocation m_7295_() {
        return ID;
    }

    public void trigger(ServerPlayer player, WitherStormEntity entity) {
        LootContext context = EntityPredicate.m_36616_(player, entity);
        this.m_66234_(player, EscapeWitherStormTrigger::lambda$trigger$0 /* captured: context */);
    }

    protected Instance createInstance(JsonObject object, ContextAwarePredicate player, DeserializationContext parser) {
        ContextAwarePredicate entity = EntityPredicate.m_285855_(object, "entity", parser);
        return new Instance(ID, player, entity);
    }
}
