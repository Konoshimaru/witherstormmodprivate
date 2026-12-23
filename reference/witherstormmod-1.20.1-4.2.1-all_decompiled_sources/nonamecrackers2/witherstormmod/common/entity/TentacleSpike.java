/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.Iterator;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class TentacleSpike
extends Entity
implements TraceableEntity {
    @Nullable
    private UUID ownerUUID;
    @Nullable
    private LivingEntity owner;
    private boolean sentSpikeEvent;
    private int warmupDelayTicks;
    private int lifeTicks;
    private boolean clientSideAttackStarted;
    private float damageModifier;

    public TentacleSpike(EntityType<? extends TentacleSpike> type, Level level) {
        super(type, level);
        this.lifeTicks = 22;
    }

    public TentacleSpike(Level level, double x, double y, double z, float angle, int warmupDelay, LivingEntity owner, float damageModifier) {
        this((EntityType<? extends TentacleSpike>)(EntityType)(EntityType)WitherStormModEntityTypes.TENTACLE_SPIKE.get(), level);
        this.warmupDelayTicks = warmupDelay;
        this.setOwner(owner);
        this.m_146922_(angle * 57.295776f);
        this.m_6034_(x, y, z);
        this.damageModifier = damageModifier;
    }

    protected void m_8097_() {
    }

    public void setOwner(@Nullable LivingEntity entity) {
        this.owner = entity;
        this.ownerUUID = entity == null ? null : entity.m_20148_();
    }

    public @Nullable LivingEntity getOwner() {
        if (this.owner == null) {
            if (this.ownerUUID != null) {
                Level var2 = this.m_9236_();
                if (var2 instanceof ServerLevel) {
                    ServerLevel level = (ServerLevel)var2;
                    Entity entity = level.m_8791_(this.ownerUUID);
                    if (entity instanceof LivingEntity) {
                        this.owner = (LivingEntity)entity;
                    }
                }
            }
        }
        return this.owner;
    }

    protected void m_7378_(CompoundTag tag) {
        this.warmupDelayTicks = tag.m_128451_("WarmupDelay");
        if (tag.m_128403_("Owner")) {
            this.ownerUUID = tag.m_128342_("Owner");
        }
        this.damageModifier = tag.m_128457_("DamageModifier");
    }

    protected void m_7380_(CompoundTag tag) {
        tag.m_128405_("WarmupDelay", this.warmupDelayTicks);
        if (this.ownerUUID != null) {
            tag.m_128362_("Owner", this.ownerUUID);
        }
        tag.m_128350_("DamageModifier", this.damageModifier);
    }

    public void m_8119_() {
        block344: {
            super.m_8119_();
            if (this.m_9236_().f_46443_) {
                if (!this.clientSideAttackStarted) break block344;
                this.lifeTicks = this.lifeTicks - 1;
                if (this.lifeTicks != 20) break block344;
                int i = 0;
                while (true) {
                    if (i >= 12) break;
                    double d0 = this.m_20185_() + (this.f_19796_.m_188500_() * 2.0 - 1.0) * (double)this.m_20205_() * 0.5;
                    double d1 = this.m_20186_() + 0.05 + this.f_19796_.m_188500_() * 2.0;
                    double d2 = this.m_20189_() + (this.f_19796_.m_188500_() * 2.0 - 1.0) * (double)this.m_20205_() * 0.5;
                    double d3 = (this.f_19796_.m_188500_() * 2.0 - 1.0) * 0.3;
                    double d4 = 0.3 + this.f_19796_.m_188500_() * 0.3;
                    double d5 = (this.f_19796_.m_188500_() * 2.0 - 1.0) * 0.3;
                    this.m_9236_().m_7106_(ParticleTypes.f_123797_, d0, d1, d2, d3, d4, d5);
                    i++;
                    continue;
                }
            } else {
                if ((this.warmupDelayTicks = this.warmupDelayTicks - 1) < 0) {
                    if (this.warmupDelayTicks == -2) {
                        Iterator var1 = this.m_9236_().m_45976_(LivingEntity.class, this.m_20191_().m_82377_(0.6, 0.0, 0.6)).iterator();
                        while (true) {
                            if (!var1.hasNext()) break;
                            LivingEntity entity = (LivingEntity)var1.next();
                            this.dealDamageTo(entity);
                            continue;
                        }
                    }
                    if (!this.sentSpikeEvent) {
                        this.m_9236_().m_7605_(this, (byte)4);
                        this.sentSpikeEvent = true;
                    }
                    if ((this.lifeTicks = this.lifeTicks - 1) < 0) {
                        this.m_146870_();
                    }
                }
            }
        }
    }

    private void dealDamageTo(LivingEntity entity) {
        LivingEntity owner = this.getOwner();
        if (entity.m_6084_()) {
            if (!entity.m_20147_()) {
                if (entity != owner) {
                    if (owner == null) {
                        entity.m_6469_((DamageSource)this.m_269291_().m_269425_(), 6f);
                    } else {
                        if (owner.m_7307_(entity)) {
                            return;
                        }
                        entity.m_6469_((DamageSource)this.m_269291_().m_269104_(this, owner), 6f + this.damageModifier);
                    }
                }
            }
        }
    }

    public void m_7822_(byte event) {
        super.m_7822_(event);
        if (event == 4) {
            this.clientSideAttackStarted = true;
            if (!this.m_20067_()) {
                this.m_9236_().m_7785_(this.m_20185_(), this.m_20186_(), this.m_20189_(), (SoundEvent)WitherStormModSoundEvents.TENTACLE_SPIKE_STAB.get(), (SoundSource)this.m_5720_(), 1f, this.f_19796_.m_188501_() * 0.2f + 0.85f, false);
            }
        }
    }

    public float getAnimationProgress(float partialTick) {
        if (!this.clientSideAttackStarted) {
            return 0f;
        }
        int i = this.lifeTicks - 2;
        return i <= 0 ? 1f : 1f - ((float)i - partialTick) / 20f;
    }
}
