/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class CreateLoopingSoundMessage
extends Packet {
    private int entityId;
    private byte phase;
    private double x;
    private double y;
    private double z;

    public CreateLoopingSoundMessage(WitherStormEntity entity) {
        super(true);
        this.entityId = entity.m_19879_();
        this.phase = (byte)entity.getPhase();
        this.x = entity.m_20185_();
        this.y = entity.m_20188_();
        this.z = entity.m_20189_();
    }

    public CreateLoopingSoundMessage() {
        super(false);
    }

    public int getEntityID() {
        return this.entityId;
    }

    public byte getPhase() {
        return this.phase;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.entityId);
        buffer.writeByte(this.phase);
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
    }

    public void decode(FriendlyByteBuf buffer) throws IllegalArgumentException, IndexOutOfBoundsException {
        this.entityId = buffer.m_130242_();
        this.phase = buffer.readByte();
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "CreateLoopingSoundMessage[id=" + this.entityId + ", phase=" + this.phase + ", x=" + this.x + ", y=" + this.y + ", z=" + this.z + "]";
    }
}
