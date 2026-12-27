/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.witherstormmod.common.packet.DistantRendererMessage;

public class StormAttributesMessage
extends DistantRendererMessage {
    private int entityId;
    private List<ClientboundUpdateAttributesPacket.AttributeSnapshot> attributes = (List<ClientboundUpdateAttributesPacket.AttributeSnapshot>)(List)Lists.newArrayList();

    public StormAttributesMessage(List<Integer> applicable, int id, Collection<AttributeInstance> attributes) {
        super(true, applicable);
        this.entityId = id;
        Iterator var4 = attributes.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            AttributeInstance attribute = (AttributeInstance)var4.next();
            this.attributes.add(new ClientboundUpdateAttributesPacket.AttributeSnapshot(attribute.m_22099_(), attribute.m_22115_(), attribute.m_22122_()));
        }
    }

    public StormAttributesMessage(List<Integer> applicable, int id, List<ClientboundUpdateAttributesPacket.AttributeSnapshot> attributes) {
        super(true, applicable);
        this.entityId = id;
        this.attributes = attributes;
    }

    public StormAttributesMessage() {
        super(false, Lists.newArrayList());
    }

    public int getEntityID() {
        return this.entityId;
    }

    public List<ClientboundUpdateAttributesPacket.AttributeSnapshot> getAttributes() {
        return (List<ClientboundUpdateAttributesPacket.AttributeSnapshot>)(List)this.attributes;
    }

    public void encode(FriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.m_130130_(this.entityId);
        buffer.m_236828_(this.attributes, StormAttributesMessage::lambda$encode$1);
    }

    public void decode(FriendlyByteBuf buffer) {
        super.decode(buffer);
        this.entityId = buffer.m_130242_();
        this.attributes = buffer.m_236845_(StormAttributesMessage::lambda$decode$3 /* captured: buffer */);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$6;
    }

    public String toString() {
        return "StormAttributesMessage[id=" + this.entityId + ", properties=" + this.attributes.toString() + "]";
    }
}
