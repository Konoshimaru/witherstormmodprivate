/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$3
extends PhasometerItem.DataEntry {
    protected void apply(CompoundTag tag, WitherStormEntity storm) {
        tag.m_128379_(this.tagName, storm.getPhase() == 5 && storm.getConsumedEntities() >= storm.getConsumptionAmountForPhase(5));
    }

    public Component getDisplayText(CompoundTag tag) {
        return Component.m_237115_("description.phasometer.formidibombable").m_130940_(ChatFormatting.GOLD);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128471_(this.tagName);
    }
}
