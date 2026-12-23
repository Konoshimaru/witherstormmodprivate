/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head;

import net.minecraft.network.FriendlyByteBuf;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.HeadManager;

public record HeadManager$PackedHeadRots(byte[] xRots, byte[] yRots) {
    public void toPacket(FriendlyByteBuf buffer) {
        buffer.m_130087_(this.xRots);
        buffer.m_130087_(this.yRots);
    }

    public static HeadManager.PackedHeadRots fromPacket(FriendlyByteBuf buffer) {
        byte[] xRots = buffer.m_130052_();
        byte[] yRots = buffer.m_130052_();
        return new HeadManager.PackedHeadRots(xRots, yRots);
    }

    public static float unpack(byte b) {
        return (float)(b * 360) / 256f;
    }
}
