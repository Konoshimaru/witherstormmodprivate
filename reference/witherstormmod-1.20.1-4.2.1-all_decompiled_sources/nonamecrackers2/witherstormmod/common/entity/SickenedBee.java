/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import org.jetbrains.annotations.NotNull;

public class SickenedBee
extends Bee
implements WitherSickened,
Enemy {
    private static final EntityDataAccessor<Boolean> CONVERTING = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(SickenedBee.class, EntityDataSerializers.f_135035_);
    public static final Predicate<BlockState> TAINTABLE = SickenedBee::lambda$static$0;
    private final WitherSickened.Data sickenedData = new WitherSickened.Data();
    private int underWaterTicks;

    public SickenedBee(EntityType<? extends SickenedBee> type, Level level) {
        super(type, level);
    }

    @NotNull
    public @NotNull MobType m_6336_() {
        return WitherStormModMobTypes.SICKENED;
    }

    protected void m_8099_() {
        super.m_8099_();
        this.f_21345_.m_262460_(SickenedBee::lambda$registerGoals$1);
        this.f_21345_.m_25352_(7, new SickenedBee.TaintGoal());
        this.f_21346_.m_262460_(SickenedBee::lambda$registerGoals$2);
        this.f_21346_.m_25352_(1, (Goal)new HurtByTargetGoal(this, new Class[0]).m_26044_(new Class[0]));
        this.f_21346_.m_25352_(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.f_21346_.m_25352_(3, new SickenedMobsAttackGoal(this));
    }

    protected void m_8024_() {
        if (this.m_20072_()) {
            this.underWaterTicks = this.underWaterTicks + 1;
        } else {
            this.underWaterTicks = 0;
        }
        if (this.underWaterTicks > 200) {
            this.m_6469_((DamageSource)this.m_269291_().m_269063_(), 1f);
        }
        if (!this.m_9236_().f_46443_) {
            this.m_21666_((ServerLevel)this.m_9236_(), false);
        }
    }

    public static AttributeSupplier.Builder m_27858_() {
        return Monster.m_33035_().m_22268_(Attributes.f_22279_, 0.3).m_22268_(Attributes.f_22276_, 15.0).m_22268_(Attributes.f_22280_, 1.2).m_22268_(Attributes.f_22281_, 2.0).m_22268_(Attributes.f_22277_, 48.0);
    }

    public boolean m_27854_() {
        return false;
    }

    public boolean m_27856_() {
        return false;
    }

    public void m_8107_() {
        super.m_8107_();
    }

    public void m_8119_() {
        super.m_8119_();
        this.sickenedTick();
        if (this.f_19797_ % 4 == 0) {
            double d0 = this.m_20185_() + (double)this.f_19796_.m_188501_();
            double d1 = this.m_20186_() + (double)this.f_19796_.m_188501_();
            double d2 = this.m_20189_() + (double)this.f_19796_.m_188501_();
            this.m_9236_().m_7106_((ParticleOptions)WitherStormModParticleTypes.PHLEGM.get(), d0 - 0.5, d1, d2 - 0.5, 0.0, 0.0, 0.0);
        }
    }

    public <T extends Mob> T m_21406_(EntityType<T> type, boolean loot) {
        return (T)this.sickenedConvertTo(type, loot);
    }

    public boolean m_214076_(ServerLevel level, LivingEntity entity) {
        return this.sickenedInfect(entity);
    }

    @NotNull
    public @NotNull InteractionResult m_6071_(Player player, InteractionHand hand) {
        InteractionResult result = this.sickenedMobInteract(player, hand);
        if (result != null) {
            return result;
        }
        return super.m_6071_(player, hand);
    }

    public boolean m_147207_(MobEffectInstance effect, Entity entity) {
        return !(!this.sickenedAddEffect(effect, entity)) && (!(!super.m_147207_(effect, entity)));
    }

    public boolean m_6785_(double dist) {
        return false;
    }

    public float m_6100_() {
        return this.sickenedGetVoicePitch(1.15f, 0.65f);
    }

    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        this.sickenedSave(tag);
    }

    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.sickenedRead(tag);
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(CONVERTING, Boolean.valueOf(false));
    }

    public WitherSickened.Data getData() {
        return this.sickenedData;
    }

    public boolean isConverting() {
        return ((Boolean)this.f_19804_.m_135370_(CONVERTING)).booleanValue();
    }

    public void setConverting(boolean flag) {
        this.f_19804_.m_135381_(CONVERTING, Boolean.valueOf(flag));
    }

    public float getSickenedEquipmentDropChance(EquipmentSlot slot) {
        return this.m_21519_(slot);
    }

    public boolean m_6549_(EntityType<?> type) {
        return !(type == WitherStormModEntityTypes.WITHERED_SYMBIONT.get()) && (!(!super.m_6549_((EntityType)type)));
    }

    public Bee m_142606_(ServerLevel level, AgeableMob mob) {
        return null;
    }

    public boolean m_6898_(ItemStack stack) {
        return false;
    }

    public boolean m_6779_(LivingEntity entity) {
        return !(!super.m_6779_(entity)) && (!(!this.sickenedCanAttack(entity)));
    }

    public boolean m_7327_(Entity target) {
        boolean flag = target.m_6469_((DamageSource)this.m_269291_().m_269396_(this), (float)(int)this.m_21133_(Attributes.f_22281_));
        if (flag) {
            this.addPotentWitherToTarget(target);
            this.m_5496_(SoundEvents.f_11692_, 1f, 0.8f);
        }
        return flag;
    }

    public boolean m_6469_(DamageSource source, float amount) {
        if (!this.sickenedCanBeHurt(source, amount)) {
            return false;
        }
        return super.m_6469_(source, amount);
    }
}
