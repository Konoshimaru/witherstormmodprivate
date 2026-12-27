/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.packet.DistantRendererMessage;

public class RemoveStormFromDistantRendererMessage
extends DistantRendererMessage {
    private int id;

    public RemoveStormFromDistantRendererMessage(List<Integer> applicable, WitherStormEntity entity) {
        super(true, applicable);
        this.id = entity.m_19879_();
    }

    public RemoveStormFromDistantRendererMessage() {
        super(false, Lists.newArrayList());
    }

    public int getId() {
        return this.id;
    }

    public void encode(FriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.m_130130_(this.id);
    }

    public void decode(FriendlyByteBuf buffer) {
        super.decode(buffer);
        this.id = buffer.m_130242_();
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "RemoveStormFromDistantRendererMessage[id=" + this.id + "]";
    }
}
