/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.mixin.IMixinSynchedEntityData;

public abstract class DistantRendererMessage
extends Packet {
    private List<Integer> applicable;

    protected DistantRendererMessage(boolean valid, List<Integer> applicable) {
        super(valid);
        this.applicable = applicable;
    }

    public void decode(FriendlyByteBuf buffer) throws IllegalArgumentException, IndexOutOfBoundsException {
        int length = buffer.m_130242_();
        List<Integer> applicable = (List<Integer>)(List)Lists.newArrayList();
        for (int i = 0; i < length; i++) {
            applicable.add(Integer.valueOf(buffer.m_130242_()));
        }
        this.applicable = applicable;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.applicable.size());
        Objects.requireNonNull(buffer);
        this.applicable.forEach(buffer::m_130130_);
    }

    public List<Integer> getApplicable() {
        return (List<Integer>)(List)this.applicable;
    }

    protected static List<SynchedEntityData.DataValue<?>> getPackedData(SynchedEntityData data) {
        IMixinSynchedEntityData mixinData = (IMixinSynchedEntityData)data;
        List<SynchedEntityData.DataValue<?>> values = (List<SynchedEntityData.DataValue<?>>)(List)Lists.newArrayList();
        mixinData.getLock().readLock().lock();
        ObjectIterator var3 = mixinData.getItemsById().values().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            SynchedEntityData.DataItem<?> item = (SynchedEntityData.DataItem<?>)(SynchedEntityData.DataItem)(SynchedEntityData.DataItem)var3.next();
            values.add(item.m_253123_());
        }
        mixinData.getLock().readLock().unlock();
        return values;
    }
}
