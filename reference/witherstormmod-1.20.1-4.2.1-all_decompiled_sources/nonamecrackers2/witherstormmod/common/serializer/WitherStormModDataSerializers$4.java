/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.serializer;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.serializer.WitherStormModDataSerializers;

class WitherStormModDataSerializers$4
implements EntityDataSerializer<Optional<Vec3>> {
    WitherStormModDataSerializers$4() {
    }

    public void write(FriendlyByteBuf buffer, Optional<Vec3> vector) {
        buffer.writeBoolean(vector.isPresent());
        vector.ifPresent(WitherStormModDataSerializers.4::lambda$write$0 /* captured: buffer */);
    }

    public Optional<Vec3> read(FriendlyByteBuf buffer) {
        return (Optional<Vec3>)(Optional)(buffer.readBoolean() ? Optional.of(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())) : Optional.empty());
    }

    public Optional<Vec3> copy(Optional<Vec3> vector) {
        return (Optional<Vec3>)(Optional)vector;
    }
}
