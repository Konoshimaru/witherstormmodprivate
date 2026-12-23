/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;

public class WitherStormModDataSerializers$EnumDataSerializer<T extends Enum<T>>
implements EntityDataSerializer<T> {
    private final Class<T> enumClass;

    private WitherStormModDataSerializers$EnumDataSerializer(Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    public void write(FriendlyByteBuf buffer, T enub) {
        buffer.m_130068_(enub);
    }

    public T read(FriendlyByteBuf buffer) {
        return (T)buffer.m_130066_(this.enumClass);
    }

    public T copy(T enub) {
        return enub;
    }
}
