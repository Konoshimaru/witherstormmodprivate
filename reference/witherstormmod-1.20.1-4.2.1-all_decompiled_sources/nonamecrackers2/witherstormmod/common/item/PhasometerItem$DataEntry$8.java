/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$8
extends PhasometerItem.DataEntry {
    protected void apply(CompoundTag tag, WitherStormEntity storm) {
        Vec3 pos = storm.getUltimateTargetPos();
        if (pos != null) {
            Vec3 normal = new Vec3(pos.f_82479_, storm.m_20186_(), pos.f_82481_).m_82546_(storm.m_20182_()).m_82541_();
            tag.m_128359_(this.tagName, (String)Direction.m_122366_(normal.f_82479_, normal.f_82480_, normal.f_82481_).m_122433_());
        } else {
            tag.m_128473_(this.tagName);
        }
    }

    public Component getDisplayText(CompoundTag tag) {
        Object[] tmp0 = new Object[1];
        tmp0[0] = tag.m_128461_(this.tagName);
        return Component.m_237110_("description.phasometer.ultimateTargetDirection", tmp0).m_130940_(ChatFormatting.LIGHT_PURPLE);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128441_(this.tagName);
    }
}
