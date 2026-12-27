/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class ActivateSuperBeaconTrigger
extends SimpleCriterionTrigger<ActivateSuperBeaconTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("witherstormmod", "activate_super_beacon");

    public ResourceLocation m_7295_() {
        return ID;
    }

    protected TriggerInstance createInstance(JsonObject obj, ContextAwarePredicate player, DeserializationContext contet) {
        MinMaxBounds.Ints totalActivated = MinMaxBounds.Ints.m_55373_(obj.get("total_activated"));
        return new TriggerInstance(player, totalActivated);
    }

    public void trigger(ServerPlayer player, int totalActivated) {
        this.m_66234_(player, ActivateSuperBeaconTrigger::lambda$trigger$0 /* captured: totalActivated */);
    }
}
