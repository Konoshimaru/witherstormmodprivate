/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.phys.Vec2;

class WitherStormModDataSerializers$3
implements EntityDataSerializer<Vec2> {
    WitherStormModDataSerializers$3() {
    }

    public void write(FriendlyByteBuf buffer, Vec2 vector) {
        buffer.writeFloat(vector.f_82470_);
        buffer.writeFloat(vector.f_82471_);
    }

    public Vec2 read(FriendlyByteBuf buffer) {
        return new Vec2(buffer.readFloat(), buffer.readFloat());
    }

    public Vec2 copy(Vec2 vector) {
        return new Vec2(vector.f_82470_, vector.f_82471_);
    }
}
