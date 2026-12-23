/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.ultimatetarget.UltimateTargetManager;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$6
extends PhasometerItem.DataEntry {
    protected void apply(CompoundTag tag, WitherStormEntity storm) {
        UltimateTargetManager manager = (UltimateTargetManager)storm.getUltimateTargetManager().orElse(null);
        if (manager != null) {
            tag.m_128379_(this.tagName, manager.isTargetStationary());
        } else {
            tag.m_128379_(this.tagName, false);
        }
    }

    public Component getDisplayText(CompoundTag tag) {
        return Component.m_237115_("description.phasometer.chasing").m_130940_(ChatFormatting.GOLD);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128471_(this.tagName);
    }
}
