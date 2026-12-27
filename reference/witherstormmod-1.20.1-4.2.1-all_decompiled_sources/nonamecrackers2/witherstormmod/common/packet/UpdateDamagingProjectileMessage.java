/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraftforge.network.NetworkEvent;
import nonamecrackers2.crackerslib.common.packet.Packet;

public class UpdateDamagingProjectileMessage
extends Packet {
    private int entityId;
    private double xPower;
    private double yPower;
    private double zPower;

    public UpdateDamagingProjectileMessage(AbstractHurtingProjectile entity) {
        super(true);
        this.entityId = entity.m_19879_();
        this.xPower = entity.f_36813_;
        this.yPower = entity.f_36814_;
        this.zPower = entity.f_36815_;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public double getXPower() {
        return this.xPower;
    }

    public double getYPower() {
        return this.yPower;
    }

    public double getZPower() {
        return this.zPower;
    }

    public UpdateDamagingProjectileMessage() {
        super(false);
    }

    public void decode(FriendlyByteBuf buffer) {
        this.entityId = buffer.m_130242_();
        this.xPower = buffer.readDouble();
        this.yPower = buffer.readDouble();
        this.zPower = buffer.readDouble();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.m_130130_(this.entityId);
        buffer.writeDouble(this.xPower);
        buffer.writeDouble(this.yPower);
        buffer.writeDouble(this.zPower);
    }

    public Runnable getProcessor(NetworkEvent.Context context) {
        return this::lambda$getProcessor$2;
    }

    public String toString() {
        return "UpdateDamagingProjectileMessage[id=" + this.entityId + ", xPower=" + this.xPower + ", yPower=" + this.yPower + ", zPower=" + this.zPower + "]";
    }
}
