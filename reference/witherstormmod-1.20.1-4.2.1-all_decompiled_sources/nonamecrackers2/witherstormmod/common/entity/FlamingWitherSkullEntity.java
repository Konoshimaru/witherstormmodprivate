/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.packet.UpdateDamagingProjectileMessage;
import org.jetbrains.annotations.NotNull;

public class FlamingWitherSkullEntity
extends AbstractHurtingProjectile
implements IEntityAdditionalSpawnData {
    public FlamingWitherSkullEntity(EntityType<? extends FlamingWitherSkullEntity> type, Level world) {
        super(type, world);
    }

    public FlamingWitherSkullEntity(EntityType<? extends FlamingWitherSkullEntity> type, Level world, LivingEntity owner, double x, double y, double z) {
        super(type, owner, x, y, z, world);
        this.f_36813_ = x * 0.1;
        this.f_36814_ = y * 0.1;
        this.f_36815_ = z * 0.1;
    }

    public FlamingWitherSkullEntity(Level world, LivingEntity owner, double x, double y, double z) {
        this((EntityType<? extends FlamingWitherSkullEntity>)(EntityType)(EntityType)WitherStormModEntityTypes.FLAMING_WITHER_SKULL.get(), world, owner, x, y, z);
    }

    protected float m_6884_() {
        return 0.9f;
    }

    public boolean m_6060_() {
        return true;
    }

    public boolean m_6051_() {
        return false;
    }

    @NotNull
    protected @NotNull ParticleOptions m_5967_() {
        return !(!WitherStormMod.isAprilFools()) && (!(!((Boolean)WitherStormModConfig.CLIENT.aprilFools.get()).booleanValue())) ? ParticleTypes.f_123750_ : super.m_5967_();
    }

    protected ParticleOptions getParticle() {
        return ParticleTypes.f_123744_;
    }

    public void m_8119_() {
        super.m_8119_();
        Vec3 vec3 = this.m_20184_();
        double d0 = this.m_20185_() + vec3.f_82479_ + (double)this.f_19796_.m_188501_();
        double d1 = this.m_20186_() + vec3.f_82480_ + (double)this.f_19796_.m_188501_();
        double d2 = this.m_20189_() + vec3.f_82481_ + (double)this.f_19796_.m_188501_();
        this.m_9236_().m_7106_((ParticleOptions)this.getParticle(), d0 - 0.5, d1, d2 - 0.5, 0.0, 0.0, 0.0);
    }

    protected void m_5790_(@NotNull EntityHitResult ray) {
        super.m_5790_(ray);
        if (!this.m_9236_().f_46443_) {
            Entity victim;
            boolean flag;
            block134: {
                victim = ray.m_82443_();
                if (victim instanceof LivingEntity) {
                    LivingEntity living = (LivingEntity)victim;
                    ItemStack use = living.m_21211_();
                    if (use.m_150930_(Items.f_42740_)) {
                        this.explodeAndDiscard();
                        return;
                    }
                }
                Entity owner = this.m_19749_();
                if (owner instanceof LivingEntity) {
                    LivingEntity livingOwner = (LivingEntity)owner;
                    flag = victim.m_6469_((DamageSource)FlamingWitherSkullEntity.damageSource(this, livingOwner), 10f);
                    if (!flag) break block134;
                    if (victim.m_6084_()) {
                        this.m_19970_(livingOwner, victim);
                        break block134;
                    } else {
                        livingOwner.m_5634_(10f);
                    }
                } else {
                    flag = victim.m_6469_((DamageSource)this.m_269291_().m_269425_(), 8f);
                }
            }
            if (flag) {
                if (victim instanceof LivingEntity) {
                    int i = 0;
                    if (this.m_9236_().m_46791_() == Difficulty.NORMAL) {
                        i = 10;
                    } else {
                        if (this.m_9236_().m_46791_() == Difficulty.HARD) {
                            i = 40;
                        }
                    }
                    if (i > 0) {
                        ((LivingEntity)victim).m_7292_(new MobEffectInstance(MobEffects.f_19615_, 180, 1));
                    }
                }
            }
        }
    }

    protected void m_6532_(@NotNull HitResult ray) {
        super.m_6532_(ray);
        if (!this.m_9236_().f_46443_ && ray.m_6662_() != HitResult.Type.ENTITY) {
            this.explodeAndDiscard();
        }
    }

    protected void explodeAndDiscard() {
        boolean flag = ForgeEventFactory.getMobGriefingEvent((Level)this.m_9236_(), (Entity)this.m_19749_());
        this.m_5496_((SoundEvent)WitherStormModSoundEvents.FLAMING_SKULL_IMPACT.get(), 6f, (this.f_19796_.m_188501_() - this.f_19796_.m_188501_()) * -0.2f + 1f);
        WitherStormModPacketHandlers.MAIN.send((PacketDistributor.PacketTarget)PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(this.m_20182_().f_82479_, this.m_20182_().f_82480_, this.m_20182_().f_82481_, 45.0, this.m_9236_().m_46472_())), new ShakeScreenMessage(20f, 4f));
        this.m_9236_().m_255391_(this, this.m_20185_(), this.m_20186_(), this.m_20189_(), (float)(((Double)WitherStormModConfig.SERVER.flamingSkullExplosionSize.get()).doubleValue() + (double)this.f_19796_.m_188503_(2)), flag, Level.ExplosionInteraction.MOB);
        this.m_146870_();
    }

    public boolean m_6469_(@NotNull DamageSource source, float amount) {
        Entity var4 = source.m_7639_();
        if (var4 instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity)var4;
            ItemStack item = entity.m_21205_();
            if (!item.m_41619_()) {
                if (item.m_41720_() instanceof SwordItem) {
                    boolean flag = super.m_6469_(source, amount);
                    if (flag && !this.m_9236_().m_5776_()) {
                        item.m_41622_(120 + this.f_19796_.m_188503_(140), entity, FlamingWitherSkullEntity::lambda$hurt$0);
                        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$hurt$1), new UpdateDamagingProjectileMessage(this));
                    }
                    return flag;
                }
            }
        }
        return false;
    }

    protected boolean m_5931_() {
        return false;
    }

    public static DamageSource damageSource(FlamingWitherSkullEntity cause, Entity entity) {
        return WitherStormModDamageTypes.source(cause.m_9236_().m_9598_(), WitherStormModDamageTypes.FLAMING_WITHER_SKULL, cause, entity);
    }

    @NotNull
    public @NotNull Packet<ClientGamePacketListener> m_5654_() {
        return (Packet<ClientGamePacketListener>)(Packet)NetworkHooks.getEntitySpawningPacket(this);
    }

    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.f_36813_);
        buffer.writeDouble(this.f_36814_);
        buffer.writeDouble(this.f_36815_);
    }

    public void readSpawnData(FriendlyByteBuf additionalData) {
        this.f_36813_ = additionalData.readDouble();
        this.f_36814_ = additionalData.readDouble();
        this.f_36815_ = additionalData.readDouble();
    }
}
