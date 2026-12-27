/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class SuperBeaconValidEffectsMessage
extends Packet {
    private Set<MobEffect> effects;

    public SuperBeaconValidEffectsMessage(Set<MobEffect> effects) {
        super(true);
        this.effects = effects;
    }

    public SuperBeaconValidEffectsMessage() {
        super(false);
    }

    public Set<MobEffect> getEffects() {
        return (Set<MobEffect>)(Set)this.effects;
    }

    public void decode(FriendlyByteBuf buffer) {
        this.effects = (Set)buffer.m_236838_(HashSet::new, SuperBeaconValidEffectsMessage::lambda$decode$0);
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_236828_(this.effects, SuperBeaconValidEffectsMessage::lambda$encode$1);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$4;
    }
}
