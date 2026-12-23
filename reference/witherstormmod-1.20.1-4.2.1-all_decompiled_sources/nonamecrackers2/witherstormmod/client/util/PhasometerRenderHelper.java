/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.util;

import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.item.PhasometerItem;

public class PhasometerRenderHelper {
    public static void renderPhasometerOverlay(ItemStack item, GuiGraphics stack, float partialTicks, int width, int height, String dotDotDot) {
        CompoundTag tag = item.m_41784_();
        Minecraft mc = Minecraft.m_91087_();
        if (tag.m_128441_(PhasometerItem.DataEntry.PHASE.tagName)) {
            List<PhasometerItem.DataEntry> entries = (List<PhasometerItem.DataEntry>)(List)PhasometerItem.getEntries(tag);
            int i = 0;
            while (true) {
                if (i >= entries.size()) break;
                Component text = ((PhasometerItem.DataEntry)entries.get(i)).getDisplayText(tag);
                Objects.requireNonNull(mc.f_91062_);
                stack.m_280653_(mc.f_91062_, text, width / 2, 30 + i * (9 + 2), -1);
                i++;
            }
        } else {
            Component text;
            if (tag.m_128441_(PhasometerItem.DataEntry.OBSTRUCTED.tagName)) {
                text = PhasometerItem.DataEntry.OBSTRUCTED.getDisplayText(tag);
            } else {
                Object[] tmp0 = new Object[1];
                tmp0[0] = dotDotDot;
                text = Component.m_237110_("description.phasometer.searching", tmp0).m_130940_(ChatFormatting.GRAY);
            }
            stack.m_280653_(mc.f_91062_, text, width / 2, 30, -1);
        }
    }
}
