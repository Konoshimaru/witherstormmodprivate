/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$9
extends PhasometerItem.DataEntry {
    protected void apply(CompoundTag tag, WitherStormEntity storm) {
        if (storm.canEvolve(true)) {
            int progress = Math.round(storm.getPhaseProgress() * 100f);
            tag.m_128405_(this.tagName, progress);
        } else {
            tag.m_128405_(this.tagName, 100);
        }
    }

    public Component getDisplayText(CompoundTag tag) {
        Object[] tmp0 = new Object[1];
        tmp0[0] = tag.m_128451_(this.tagName) + "%";
        return Component.m_237110_("description.phasometer.phaseProgress", tmp0).m_130940_(ChatFormatting.LIGHT_PURPLE);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128441_(this.tagName);
    }
}
