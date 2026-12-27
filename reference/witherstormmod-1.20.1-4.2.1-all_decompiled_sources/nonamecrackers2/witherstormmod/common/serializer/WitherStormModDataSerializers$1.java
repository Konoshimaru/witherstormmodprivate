/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.serializer.WitherStormModDataSerializers;

class WitherStormModDataSerializers$1
implements EntityDataSerializer<Map<BlockPos, BlockState>> {
    WitherStormModDataSerializers$1() {
    }

    public void write(FriendlyByteBuf buffer, Map<BlockPos, BlockState> map) {
        buffer.m_236831_(map, WitherStormModDataSerializers.1::lambda$write$0, WitherStormModDataSerializers.1::lambda$write$1);
    }

    public Map<BlockPos, BlockState> read(FriendlyByteBuf buffer) {
        return (Map<BlockPos, BlockState>)(Map)buffer.m_236847_(WitherStormModDataSerializers.1::lambda$read$2, WitherStormModDataSerializers.1::lambda$read$3);
    }

    public Map<BlockPos, BlockState> copy(Map<BlockPos, BlockState> map) {
        return new HashMap(map);
    }
}
