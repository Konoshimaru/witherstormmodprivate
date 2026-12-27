/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class TentacleEntity$UpdateAnimationMessage
extends Packet {
    private int id;
    private int anim;

    public TentacleEntity$UpdateAnimationMessage(int entityId, int anim) {
        super(true);
        this.id = entityId;
        this.anim = anim;
    }

    public TentacleEntity$UpdateAnimationMessage() {
        super(false);
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.id);
        buffer.writeInt(this.anim);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.id = buffer.m_130242_();
        this.anim = buffer.readInt();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$3 /* captured: context */;
    }
}
