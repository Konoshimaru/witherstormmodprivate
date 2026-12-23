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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootContext;

public class CuredSickenedMobTrigger
extends SimpleCriterionTrigger<CuredSickenedMobTrigger.Instance> {
    private static final ResourceLocation ID = new ResourceLocation("witherstormmod", "cured_sickened_mob");

    public ResourceLocation m_7295_() {
        return ID;
    }

    public void trigger(ServerPlayer player, Mob entity, Mob conversion) {
        LootContext entityContext = EntityPredicate.m_36616_(player, entity);
        LootContext conversionContext = EntityPredicate.m_36616_(player, conversion);
        this.m_66234_(player, CuredSickenedMobTrigger::lambda$trigger$0 /* captured: entityContext, conversionContext */);
    }

    protected Instance createInstance(JsonObject object, ContextAwarePredicate player, DeserializationContext parser) {
        ContextAwarePredicate sickened = EntityPredicate.m_285855_(object, "sickened", parser);
        ContextAwarePredicate conversion = EntityPredicate.m_285855_(object, "converison", parser);
        return new Instance(ID, player, sickened, conversion);
    }
}
