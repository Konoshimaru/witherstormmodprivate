/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$7
extends PhasometerItem.DataEntry {
    protected void apply(CompoundTag tag, WitherStormEntity storm) {
        LivingEntity target = storm.getUltimateTarget();
        if (target != null) {
            tag.m_128359_(this.tagName, (String)target.m_5446_().getString());
        } else {
            tag.m_128473_(this.tagName);
        }
    }

    public Component getDisplayText(CompoundTag tag) {
        Object[] tmp0 = new Object[1];
        tmp0[0] = tag.m_128461_(this.tagName);
        return Component.m_237110_("description.phasometer.ultimateTarget", tmp0).m_130940_(ChatFormatting.LIGHT_PURPLE);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128441_(this.tagName);
    }
}
