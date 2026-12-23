/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class UpdateEffectInstanceMessage
extends Packet {
    private int entityId;
    private byte effectId;
    private byte amplifier;
    private int duration;
    private boolean showDuration;

    public UpdateEffectInstanceMessage(int entityId, MobEffectInstance effect, boolean showDuration) {
        super(true);
        this.entityId = entityId;
        this.effectId = (byte)(MobEffect.m_19459_((MobEffect)effect.m_19544_()) & 255);
        this.amplifier = (byte)(effect.m_19564_() & 255);
        if (effect.m_19557_() > 32767) {
            this.duration = 32767;
        } else {
            this.duration = effect.m_19557_();
        }
        this.showDuration = showDuration;
    }

    public UpdateEffectInstanceMessage() {
        super(false);
    }

    public int getEntityID() {
        return this.entityId;
    }

    public byte getEffectID() {
        return this.effectId;
    }

    public byte getAmplifier() {
        return this.amplifier;
    }

    public int getDuration() {
        return this.duration;
    }

    public boolean shouldShowDuration() {
        return this.showDuration;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.entityId);
        buffer.writeByte(this.effectId);
        buffer.writeByte(this.amplifier);
        buffer.m_130130_(this.duration);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.entityId = buffer.m_130242_();
        this.effectId = buffer.readByte();
        this.amplifier = buffer.readByte();
        this.duration = buffer.m_130242_();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "UpdateEffectInstanceMessage[id=" + this.entityId + ", effectId=" + this.effectId + ", amplifer=" + this.amplifier + ", duration=" + this.duration + ", showDuration=" + this.showDuration + "]";
    }
}
