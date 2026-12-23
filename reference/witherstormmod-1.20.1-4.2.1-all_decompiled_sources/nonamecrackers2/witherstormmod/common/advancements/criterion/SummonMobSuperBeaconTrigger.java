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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class SummonMobSuperBeaconTrigger
extends SimpleCriterionTrigger<SummonMobSuperBeaconTrigger.Instance> {
    private static final ResourceLocation ID = new ResourceLocation("witherstormmod", "summon_mob_withered_beacon");

    public ResourceLocation m_7295_() {
        return ID;
    }

    protected Instance createInstance(JsonObject object, ContextAwarePredicate player, DeserializationContext context) {
        ContextAwarePredicate summoned = EntityPredicate.m_285855_(object, "resummoned", context);
        return new Instance(player, summoned);
    }

    public void trigger(ServerPlayer player, Entity summoned) {
        LootContext context = EntityPredicate.m_36616_(player, summoned);
        this.m_66234_(player, SummonMobSuperBeaconTrigger::lambda$trigger$0 /* captured: context */);
    }
}
