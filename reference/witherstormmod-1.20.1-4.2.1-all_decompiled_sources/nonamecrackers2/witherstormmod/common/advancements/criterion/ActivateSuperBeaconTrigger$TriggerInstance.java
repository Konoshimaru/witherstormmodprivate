/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.advancements.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SerializationContext;
import nonamecrackers2.witherstormmod.common.advancements.criterion.ActivateSuperBeaconTrigger;

public class ActivateSuperBeaconTrigger$TriggerInstance
extends AbstractCriterionTriggerInstance {
    private final MinMaxBounds.Ints totalActivated;

    public ActivateSuperBeaconTrigger$TriggerInstance(ContextAwarePredicate player, MinMaxBounds.Ints totalActivated) {
        super(ActivateSuperBeaconTrigger.ID, player);
        this.totalActivated = totalActivated;
    }

    public boolean matches(int activated) {
        return this.totalActivated.m_55390_(activated);
    }

    public JsonObject m_7683_(SerializationContext context) {
        JsonObject obj = super.m_7683_(context);
        obj.add("level", (JsonElement)this.totalActivated.m_55328_());
        return obj;
    }
}
