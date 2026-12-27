/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class CommandBlockEntity$ModeAnimationMessage
extends Packet {
    private int id;
    private int anim;

    public CommandBlockEntity$ModeAnimationMessage(int entityId, int anim) {
        super(true);
        this.id = entityId;
        this.anim = anim;
    }

    public CommandBlockEntity$ModeAnimationMessage() {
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
