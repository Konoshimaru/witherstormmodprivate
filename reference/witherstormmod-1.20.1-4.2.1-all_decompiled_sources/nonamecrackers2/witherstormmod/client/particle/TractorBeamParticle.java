/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.entity.WitherStormBase;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;

public class TractorBeamParticle
extends SimpleAnimatedParticle {
    private final int storm;
    private final int head;
    private Vec3 pos;

    public TractorBeamParticle(int storm, int head, ClientLevel world, double x, double y, double z, double dX, double dY, double dZ, SpriteSet sprite) {
        super(world, x, y, z, sprite, 0f);
        this.storm = storm;
        this.head = head;
        this.f_107215_ = dX;
        this.f_107216_ = dY;
        this.f_107217_ = dZ;
        this.f_172258_ = 1f;
        this.f_107225_ = 20 + this.f_107223_.m_188503_(30);
        this.f_107663_ = 0.1f;
        this.f_107219_ = false;
        this.pos = new Vec3(this.f_107212_, this.f_107213_, this.f_107214_);
    }

    public ParticleRenderType m_7556_() {
        return ParticleRenderType.f_107432_;
    }

    public void m_5989_() {
        super.m_5989_();
        this.pos = new Vec3(this.f_107212_, this.f_107213_, this.f_107214_);
        if (!this.canExist()) {
            this.m_107274_();
        }
    }

    public <T extends LivingEntity & WitherStormBase> boolean canExist() {
        Entity entity = this.f_107208_.m_6815_(this.storm);
        if (!(entity instanceof LivingEntity)) {
            return false;
        }
        if (!(entity instanceof WitherStormBase)) {
            return false;
        }
        T storm = (T)(LivingEntity)entity;
        if (!TractorBeamHelper.isInsideTractorBeam(this.pos, storm, 4.0, this.head)) {
            return false;
        }
        return true;
    }
}
