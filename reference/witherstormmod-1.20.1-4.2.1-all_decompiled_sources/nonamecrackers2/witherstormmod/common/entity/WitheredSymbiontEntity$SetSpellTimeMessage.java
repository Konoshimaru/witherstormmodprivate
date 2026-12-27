/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class WitheredSymbiontEntity$SetSpellTimeMessage
extends Packet {
    private int id;
    private int time;

    public WitheredSymbiontEntity$SetSpellTimeMessage(int id, int time) {
        super(true);
        this.id = id;
        this.time = time;
    }

    public WitheredSymbiontEntity$SetSpellTimeMessage() {
        super(false);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.id = buffer.m_130242_();
        this.time = buffer.readInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.id);
        buffer.writeInt(this.time);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$3 /* captured: context */;
    }
}
