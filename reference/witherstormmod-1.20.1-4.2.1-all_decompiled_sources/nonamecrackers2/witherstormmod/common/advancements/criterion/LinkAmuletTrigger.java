/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class LinkAmuletTrigger
extends SimpleCriterionTrigger<LinkAmuletTrigger.Instance> {
    private static final ResourceLocation ID = new ResourceLocation("witherstormmod", "link_amulet");

    public ResourceLocation m_7295_() {
        return ID;
    }

    protected Instance createInstance(JsonObject object, ContextAwarePredicate player, DeserializationContext context) {
        ContextAwarePredicate linked = EntityPredicate.m_285855_(object, "linked", context);
        MinMaxBounds.Ints totalLinked = MinMaxBounds.Ints.m_55373_(object.get("total_linked"));
        return new Instance(player, linked, totalLinked);
    }

    public void trigger(ServerPlayer player, Entity linked, int totalLinked) {
        LootContext context = EntityPredicate.m_36616_(player, linked);
        this.m_66234_(player, LinkAmuletTrigger::lambda$trigger$0 /* captured: context, totalLinked */);
    }
}
