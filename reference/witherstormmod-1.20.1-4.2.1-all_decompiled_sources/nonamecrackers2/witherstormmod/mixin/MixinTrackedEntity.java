/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.mixin;

import java.util.List;
import java.util.Objects;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.packet.StormAttributesMessage;
import nonamecrackers2.witherstormmod.common.packet.StormMetadataMessage;
import nonamecrackers2.witherstormmod.common.packet.StormTeleportMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormHeadLookMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormPositionMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateStormVelocityMessage;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.minecraft.server.level.ChunkMap$TrackedEntity"})
public class MixinTrackedEntity {
    @Shadow
    @Final
    private Entity f_140472_;

    @Inject(method={"broadcast"}, at={@At(value="TAIL")})
    public void witherstormmod$copyVanillaAndSendToDistantRenderer_broadcast(Packet<?> packet, CallbackInfo ci) {
        Entity var4 = this.f_140472_;
        if (var4 instanceof WitherStormEntity) {
            WitherStormEntity storm = (WitherStormEntity)var4;
            Level tmp0 = storm.m_9236_();
            Objects.requireNonNull(tmp0);
            PacketDistributor.PacketTarget target = PacketDistributor.DIMENSION.with(tmp0::m_46472_);
            List<Integer> applicable = (List<Integer>)(List)WorldUtil.getStormIds(storm);
            if (packet instanceof ClientboundMoveEntityPacket.Rot) {
                ClientboundMoveEntityPacket.Rot rotPacket = (ClientboundMoveEntityPacket.Rot)packet;
                WitherStormModPacketHandlers.MAIN.send(target, new UpdateStormPositionMessage(applicable, this.f_140472_.m_19879_(), rotPacket.m_132531_(), rotPacket.m_132532_(), rotPacket.m_132535_()));
            } else {
                if (packet instanceof ClientboundMoveEntityPacket.Pos) {
                    ClientboundMoveEntityPacket.Pos posPacket = (ClientboundMoveEntityPacket.Pos)packet;
                    WitherStormModPacketHandlers.MAIN.send(target, new UpdateStormPositionMessage(applicable, this.f_140472_.m_19879_(), posPacket.m_178997_(), posPacket.m_178998_(), posPacket.m_178999_(), posPacket.m_132535_()));
                } else {
                    if (packet instanceof ClientboundMoveEntityPacket.PosRot) {
                        ClientboundMoveEntityPacket.PosRot posRotPacket = (ClientboundMoveEntityPacket.PosRot)packet;
                        WitherStormModPacketHandlers.MAIN.send(target, new UpdateStormPositionMessage(applicable, this.f_140472_.m_19879_(), posRotPacket.m_178997_(), posRotPacket.m_178998_(), posRotPacket.m_178999_(), posRotPacket.m_132531_(), posRotPacket.m_132532_(), posRotPacket.m_132535_()));
                    } else {
                        if (packet instanceof ClientboundTeleportEntityPacket) {
                            ClientboundTeleportEntityPacket teleportPacket = (ClientboundTeleportEntityPacket)packet;
                            WitherStormModPacketHandlers.MAIN.send(target, new StormTeleportMessage(applicable, teleportPacket.m_133545_(), teleportPacket.m_133548_(), teleportPacket.m_133549_(), teleportPacket.m_133550_(), teleportPacket.m_133551_(), teleportPacket.m_133552_(), teleportPacket.m_133553_()));
                        } else {
                            if (packet instanceof ClientboundSetEntityMotionPacket) {
                                ClientboundSetEntityMotionPacket motionPacket = (ClientboundSetEntityMotionPacket)packet;
                                WitherStormModPacketHandlers.MAIN.send(target, new UpdateStormVelocityMessage(applicable, motionPacket.m_133192_(), motionPacket.m_133195_(), motionPacket.m_133196_(), motionPacket.m_133197_()));
                            } else {
                                if (packet instanceof ClientboundRotateHeadPacket) {
                                    ClientboundRotateHeadPacket headPacket = (ClientboundRotateHeadPacket)packet;
                                    WitherStormModPacketHandlers.MAIN.send(target, new UpdateStormHeadLookMessage(applicable, storm.m_19879_(), headPacket.m_132977_()));
                                } else {
                                    if (packet instanceof ClientboundSetEntityDataPacket) {
                                        ClientboundSetEntityDataPacket dataPacket = (ClientboundSetEntityDataPacket)packet;
                                        WitherStormModPacketHandlers.MAIN.send(target, new StormMetadataMessage(applicable, dataPacket.f_133143_(), dataPacket.f_133144_()));
                                    } else {
                                        if (packet instanceof ClientboundUpdateAttributesPacket) {
                                            ClientboundUpdateAttributesPacket attributesPacket = (ClientboundUpdateAttributesPacket)packet;
                                            WitherStormModPacketHandlers.MAIN.send(target, new StormAttributesMessage(applicable, attributesPacket.m_133588_(), attributesPacket.m_133591_()));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
