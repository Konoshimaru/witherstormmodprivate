/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class CreateDebrisMessage
extends Packet {
    private int entityId;
    private boolean hidden;

    public CreateDebrisMessage(WitherStormEntity entity, boolean hidden) {
        super(true);
        this.entityId = entity.m_19879_();
        this.hidden = hidden;
    }

    public CreateDebrisMessage() {
        super(false);
    }

    public int getEntityID() {
        return this.entityId;
    }

    public boolean isDebrisHidden() {
        return this.hidden;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.entityId);
        buffer.writeBoolean(this.hidden);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.entityId = buffer.m_130242_();
        this.hidden = buffer.readBoolean();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "CreateDebrisMessage[id=" + this.entityId + ", hidden=" + this.hidden + "]";
    }
}
