/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.goal.PhantomOrbitWitherStormGoal;
import nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;
import nonamecrackers2.witherstormmod.mixin.IMixinPhantom;
import org.jetbrains.annotations.NotNull;

public class SickenedPhantom
extends Phantom
implements WitherSickened {
    private static final EntityDataAccessor<Boolean> CONVERTING = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(SickenedPhantom.class, EntityDataSerializers.f_135035_);
    private final WitherSickened.Data sickenedData = new WitherSickened.Data();

    public SickenedPhantom(EntityType<? extends SickenedPhantom> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.m_33035_().m_22268_(Attributes.f_22281_, 3.0);
    }

    @NotNull
    public @NotNull MobType m_6336_() {
        return WitherStormModMobTypes.SICKENED;
    }

    protected void m_8099_() {
        this.f_21345_.m_25352_(1, new PhantomOrbitWitherStormGoal(this, 1));
        this.f_21346_.m_25352_(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.f_21346_.m_25352_(3, new SickenedMobsAttackGoal(this));
        super.m_8099_();
    }

    protected int m_7302_(int supply) {
        return supply;
    }

    public boolean m_21527_() {
        return false;
    }

    public void m_8119_() {
        super.m_8119_();
        this.sickenedTick();
    }

    public <T extends Mob> T m_21406_(EntityType<T> type, boolean loot) {
        return (T)this.sickenedConvertTo(type, loot);
    }

    protected InteractionResult m_6071_(Player player, InteractionHand hand) {
        InteractionResult result = this.sickenedMobInteract(player, hand);
        if (result != null) {
            return result;
        }
        return super.m_6071_(player, hand);
    }

    public boolean m_6785_(double dist) {
        return this.f_21345_.m_25386_().noneMatch(SickenedPhantom::lambda$removeWhenFarAway$0);
    }

    public boolean m_147207_(MobEffectInstance effect, Entity entity) {
        return this.sickenedAddEffect(effect, entity) ? super.m_147207_(effect, entity) : false;
    }

    public boolean m_214076_(ServerLevel level, LivingEntity entity) {
        return this.sickenedInfect(entity);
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

    public boolean m_6779_(LivingEntity entity) {
        return !(!super.m_6779_(entity)) && (!(!this.sickenedCanAttack(entity)));
    }

    public void convertFrom(Mob mob) {
        Phantom phantom = (Phantom)mob;
        ((IMixinPhantom)this).setAnchorPoint((BlockPos)this.m_20183_().m_6630_(5));
        this.m_33108_(phantom.m_33172_());
    }

    public void doExtraHandling(Mob mob) {
        Phantom phantom = (Phantom)mob;
        phantom.m_33108_(this.m_33172_());
    }

    public boolean m_7327_(Entity target) {
        boolean flag = super.m_7327_(target);
        if (flag) {
            this.addWitherToTarget(target);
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
