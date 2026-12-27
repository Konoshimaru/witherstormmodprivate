/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class RemoveDistantSuperBeaconMessage
extends Packet {
    private BlockPos pos;

    public RemoveDistantSuperBeaconMessage(BlockPos pos) {
        super(true);
        this.pos = pos;
    }

    public RemoveDistantSuperBeaconMessage() {
        super(false);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public void decode(FriendlyByteBuf buffer) {
        this.pos = buffer.m_130135_();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130064_(this.pos);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }
}
