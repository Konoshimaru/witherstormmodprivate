/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import nonamecrackers2.witherstormmod.common.util.WitherStormModNBTUtil;

class WitherStormModDataSerializers$2
implements EntityDataSerializer<List<CompoundTag>> {
    WitherStormModDataSerializers$2() {
    }

    public void write(FriendlyByteBuf buffer, List<CompoundTag> list) {
        CompoundTag compound = new CompoundTag();
        compound.m_128365_("List", WitherStormModNBTUtil.writeCompoundList(list));
        buffer.m_130079_(compound);
    }

    public List<CompoundTag> read(FriendlyByteBuf buffer) {
        CompoundTag compound = buffer.m_130260_();
        return (List<CompoundTag>)(List)WitherStormModNBTUtil.readCompoundList(compound.m_128437_("List", 10));
    }

    public List<CompoundTag> copy(List<CompoundTag> list) {
        return new ArrayList(list);
    }
}
