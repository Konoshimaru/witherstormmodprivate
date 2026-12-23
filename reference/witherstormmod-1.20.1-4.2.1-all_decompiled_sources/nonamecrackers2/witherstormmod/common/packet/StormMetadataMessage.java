/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.witherstormmod.common.packet.DistantRendererMessage;

public class StormMetadataMessage
extends DistantRendererMessage {
    private int entityId;
    private List<SynchedEntityData.DataValue<?>> packedItems;

    @Deprecated
    public StormMetadataMessage(List<Integer> applicable, int id, SynchedEntityData data) {
        super(true, applicable);
        this.entityId = id;
        this.packedItems = (List<SynchedEntityData.DataValue<?>>)(List)StormMetadataMessage.getPackedData(data);
    }

    public StormMetadataMessage(List<Integer> applicable, int id, List<SynchedEntityData.DataValue<?>> packedItems) {
        super(true, applicable);
        this.entityId = id;
        this.packedItems = packedItems;
    }

    public StormMetadataMessage() {
        super(false, Lists.newArrayList());
    }

    public int getEntityID() {
        return this.entityId;
    }

    public List<SynchedEntityData.DataValue<?>> getUnpackedItems() {
        return (List<SynchedEntityData.DataValue<?>>)(List)this.packedItems;
    }

    public void encode(FriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.m_130130_(this.entityId);
        Iterator var2 = this.packedItems.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            SynchedEntityData.DataValue<?> value = (SynchedEntityData.DataValue<?>)(SynchedEntityData.DataValue)(SynchedEntityData.DataValue)var2.next();
            ((SynchedEntityData.DataValue)value).m_252897_(buffer);
        }
        buffer.writeByte(255);
    }

    public void decode(FriendlyByteBuf buffer) {
        super.decode(buffer);
        this.entityId = buffer.m_130242_();
        List<SynchedEntityData.DataValue<?>> packedData = (List<SynchedEntityData.DataValue<?>>)(List)Lists.newArrayList();
        while (true) {
            short tmp0 = buffer.readUnsignedByte();
            int j = tmp0;
            if (tmp0 == 255) break;
            packedData.add(SynchedEntityData.DataValue.m_252860_(buffer, j));
        }
        this.packedItems = packedData;
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "StormMetadataMessage[id=" + this.entityId + ", data=" + this.packedItems.toString() + "]";
    }
}
