/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

final class PhasometerItem$DataEntry$1
extends PhasometerItem.DataEntry {
    public Component getDisplayText(CompoundTag tag) {
        return Component.m_237115_("description.phasometer.obstructed").m_130940_(ChatFormatting.RED);
    }

    public boolean hasData(CompoundTag tag) {
        return tag.m_128441_(this.tagName);
    }
}
