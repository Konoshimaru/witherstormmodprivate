/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;

public class CommandBlockParticle
extends SimpleAnimatedParticle {
    public CommandBlockParticle(ClientLevel world, double x, double y, double z, double dX, double dY, double dZ, SpriteSet sprite) {
        super(world, x, y, z, sprite, 0f);
        this.f_107215_ = dX;
        this.f_107216_ = dY;
        this.f_107217_ = dZ;
        this.f_107225_ = 10 + this.f_107223_.m_188503_(12);
        this.f_107663_ = 0.03f;
        this.f_107219_ = false;
    }

    public ParticleRenderType m_7556_() {
        return ParticleRenderType.f_107432_;
    }
}
