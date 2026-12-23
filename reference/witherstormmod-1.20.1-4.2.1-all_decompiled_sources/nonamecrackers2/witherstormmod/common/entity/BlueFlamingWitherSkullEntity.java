/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.FlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;

public class BlueFlamingWitherSkullEntity
extends FlamingWitherSkullEntity {
    public BlueFlamingWitherSkullEntity(EntityType<? extends BlueFlamingWitherSkullEntity> type, Level world) {
        super(type, world);
    }

    public BlueFlamingWitherSkullEntity(EntityType<? extends BlueFlamingWitherSkullEntity> type, Level world, LivingEntity owner, double x, double y, double z) {
        super(type, world, owner, x, y, z);
    }

    public BlueFlamingWitherSkullEntity(Level world, LivingEntity owner, double x, double y, double z) {
        this((EntityType<? extends BlueFlamingWitherSkullEntity>)(EntityType)(EntityType)WitherStormModEntityTypes.BLUE_FLAMING_WITHER_SKULL.get(), world, owner, x, y, z);
    }

    protected float m_6884_() {
        return 0.85f;
    }

    protected ParticleOptions getParticle() {
        return ParticleTypes.f_123745_;
    }

    protected void explodeAndDiscard() {
        boolean flag = ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), (Entity)this.m_19749_());
        this.m_5496_((SoundEvent)WitherStormModSoundEvents.FLAMING_SKULL_IMPACT.get(), 6f, (this.f_19796_.m_188501_() - this.f_19796_.m_188501_()) * -0.2f + 0.8f);
        WitherStormModPacketHandlers.MAIN.send((PacketDistributor.PacketTarget)PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(this.m_20182_().f_82479_, this.m_20182_().f_82480_, this.m_20182_().f_82481_, 60.0, this.m_9236_().m_46472_())), new ShakeScreenMessage(20f, 6f));
        this.m_9236_().m_255391_(this, this.m_20185_(), this.m_20186_(), this.m_20189_(), (float)(((Double)WitherStormModConfig.SERVER.flamingSkullExplosionSize.get()).doubleValue() + 4.0), flag, Level.ExplosionInteraction.MOB);
        this.m_146870_();
    }

    public float m_7077_(Explosion explosion, BlockGetter blockGetter, BlockPos pos, BlockState state, FluidState fluidState, float resistance) {
        float blastResistance = state.getExplosionResistance(blockGetter, pos, explosion);
        if (blastResistance <= 1200f) {
            return state.canEntityDestroy(blockGetter, pos, this) ? Math.min(0.8f, resistance) : resistance;
        }
        return resistance;
    }
}
