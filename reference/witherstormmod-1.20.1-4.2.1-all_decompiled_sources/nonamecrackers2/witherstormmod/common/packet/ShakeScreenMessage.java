/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class ShakeScreenMessage
extends Packet {
    private float duration;
    private float power;

    public ShakeScreenMessage(float duration, float power) {
        super(true);
        this.duration = duration;
        this.power = power;
    }

    public ShakeScreenMessage() {
        super(false);
    }

    public float getDuration() {
        return this.duration;
    }

    public float getPower() {
        return this.power;
    }

    public void decode(FriendlyByteBuf buffer) {
        this.duration = buffer.readFloat();
        this.power = buffer.readFloat();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.duration);
        buffer.writeFloat(this.power);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "ShakeScreenMessage[duration=" + this.duration + ", power=" + this.power + "]";
    }
}
