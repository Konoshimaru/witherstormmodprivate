/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;
import nonamecrackers2.witherstormmod.client.init.WitherStormModClientCapabilities;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller.WitherStormBodyController;

public class WitherStormBodyController$UpdateBodyRotMessage
extends Packet {
    private float yBodyRot;
    private float xBodyRot;
    private int entityId;

    private WitherStormBodyController$UpdateBodyRotMessage(WitherStormEntity entity) {
        super(true);
        this.yBodyRot = entity.f_20883_;
        this.xBodyRot = entity.xBodyRot;
        this.entityId = entity.m_19879_();
    }

    public WitherStormBodyController$UpdateBodyRotMessage() {
        super(false);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.yBodyRot = buffer.readFloat();
        this.xBodyRot = buffer.readFloat();
        this.entityId = buffer.m_130242_();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.yBodyRot);
        buffer.writeFloat(this.xBodyRot);
        buffer.m_130130_(this.entityId);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "UpdateBodyRotMessage[yBodyRot=" + this.yBodyRot + ", xBodyRot=" + this.xBodyRot + "]";
    }

    public static void processMessage(WitherStormBodyController.UpdateBodyRotMessage message) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel world = mc.f_91073_;
        WitherStormEntity entity = (WitherStormEntity)mc.f_91073_.m_6815_(message.entityId);
        if (entity != null) {
            entity.lerpBodyRotationTo(message.xBodyRot, message.yBodyRot, 3);
        }
        world.getCapability(WitherStormModClientCapabilities.DISTANT_RENDERER).ifPresent(WitherStormBodyController.UpdateBodyRotMessage::lambda$processMessage$3 /* captured: message */);
    }
}
