/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.world.level.storage.loot.LootContext;
import nonamecrackers2.witherstormmod.common.advancements.criterion.SummonMobSuperBeaconTrigger;

public class SummonMobSuperBeaconTrigger$Instance
extends AbstractCriterionTriggerInstance {
    private final ContextAwarePredicate summoned;

    public SummonMobSuperBeaconTrigger$Instance(ContextAwarePredicate player, ContextAwarePredicate summoned) {
        super(SummonMobSuperBeaconTrigger.ID, player);
        this.summoned = summoned;
    }

    public boolean matches(LootContext context) {
        return this.summoned.m_285831_(context);
    }

    public JsonObject m_7683_(SerializationContext context) {
        JsonObject obj = super.m_7683_(context);
        obj.add("summoned", (JsonElement)this.summoned.m_286026_(context));
        return obj;
    }
}
