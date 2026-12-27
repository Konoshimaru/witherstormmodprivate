/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class PlayAdditionalLoopingSoundMessage
extends Packet {
    private int entityId;
    private SoundEvent event;
    private double x;
    private double y;
    private double z;

    public PlayAdditionalLoopingSoundMessage(WitherStormEntity entity, SoundEvent event) {
        super(true);
        this.entityId = entity.m_19879_();
        this.event = event;
        this.x = entity.m_20185_();
        this.y = entity.m_20188_();
        this.z = entity.m_20189_();
    }

    public PlayAdditionalLoopingSoundMessage() {
        super(false);
    }

    public int getEntityID() {
        return this.entityId;
    }

    public SoundEvent getSound() {
        return this.event;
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
        buffer.writeRegistryId(ForgeRegistries.SOUND_EVENTS, this.event);
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
    }

    public void decode(FriendlyByteBuf buffer) throws IllegalArgumentException, IndexOutOfBoundsException {
        this.entityId = buffer.m_130242_();
        this.event = (SoundEvent)buffer.readRegistryId();
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "PlayAdditionalLoopingSoundMessage[id=" + this.entityId + ", event=" + this.event + ", x=" + this.x + ", y=" + this.y + ", z=" + this.z + "]";
    }
}
