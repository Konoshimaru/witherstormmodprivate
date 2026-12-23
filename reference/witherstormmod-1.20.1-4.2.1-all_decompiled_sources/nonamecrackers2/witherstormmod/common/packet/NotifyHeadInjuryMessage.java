/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class NotifyHeadInjuryMessage
extends Packet {
    private int entityId;
    private byte head;

    public NotifyHeadInjuryMessage(WitherStormEntity entity, int head) {
        super(true);
        this.entityId = entity.m_19879_();
        this.head = (byte)head;
    }

    public NotifyHeadInjuryMessage() {
        super(false);
    }

    public int getEntityID() {
        return this.entityId;
    }

    public byte getHead() {
        return this.head;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        buffer.writeByte(this.head);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.head = buffer.readByte();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "NotifyHeadInjuryMessage[entityId=" + this.entityId + ", head=" + this.head + "]";
    }
}
