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
import net.minecraft.world.level.storage.loot.LootContext;
import nonamecrackers2.witherstormmod.common.advancements.criterion.LinkAmuletTrigger;

public class LinkAmuletTrigger$Instance
extends AbstractCriterionTriggerInstance {
    private final ContextAwarePredicate linked;
    private final MinMaxBounds.Ints totalLinked;

    public LinkAmuletTrigger$Instance(ContextAwarePredicate player, ContextAwarePredicate linked, MinMaxBounds.Ints totalLinked) {
        super(LinkAmuletTrigger.ID, player);
        this.linked = linked;
        this.totalLinked = totalLinked;
    }

    public boolean matches(LootContext context, int totalLinked) {
        return !(!this.linked.m_285831_(context)) && (!(!this.totalLinked.m_55390_(totalLinked)));
    }

    public JsonObject m_7683_(SerializationContext context) {
        JsonObject obj = super.m_7683_(context);
        obj.add("linked", (JsonElement)this.linked.m_286026_(context));
        obj.add("total_linked", (JsonElement)this.totalLinked.m_55328_());
        return obj;
    }
}
