/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.goal.SickenedMobsAttackGoal;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;
import org.jetbrains.annotations.NotNull;

public class SickenedCat
extends Cat
implements WitherSickened,
Enemy {
    private static final EntityDataAccessor<Boolean> CONVERTING = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(SickenedCat.class, EntityDataSerializers.f_135035_);
    private final WitherSickened.Data sickenedData = new WitherSickened.Data();

    public SickenedCat(EntityType<? extends SickenedCat> type, Level level) {
        super(type, level);
    }

    @NotNull
    public @NotNull MobType m_6336_() {
        return WitherStormModMobTypes.SICKENED;
    }

    protected void m_8099_() {
        this.f_21345_.m_25352_(0, new FloatGoal(this));
        this.f_21345_.m_25352_(1, new LeapAtTargetGoal(this, 0.3f));
        this.f_21345_.m_25352_(1, new OcelotAttackGoal(this));
        this.f_21345_.m_25352_(3, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.f_21345_.m_25352_(4, new LookAtPlayerGoal(this, Player.class, 8f));
        this.f_21346_.m_25352_(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.f_21346_.m_25352_(3, new SickenedMobsAttackGoal(this));
    }

    public static AttributeSupplier.Builder m_28168_() {
        return Monster.m_33035_().m_22268_(Attributes.f_22279_, 0.32).m_22268_(Attributes.f_22276_, 20.0).m_22268_(Attributes.f_22281_, 4.0).m_22268_(Attributes.f_22277_, 24.0);
    }

    public boolean m_21825_() {
        return false;
    }

    public boolean m_7307_(Entity entity) {
        return false;
    }

    public void m_21828_(Player player) {
    }

    public boolean m_6779_(LivingEntity entity) {
        if (entity instanceof Player) {
            Player player = (Player)entity;
            if (!(!this.m_21830_(player)) && (!(player.m_7500_()) && (!(player.m_5833_())))) {
                return true;
            }
        }
        return !(!super.m_6779_(entity)) && (!(!this.sickenedCanAttack(entity)));
    }

    public void m_8107_() {
        super.m_8107_();
    }

    public void m_8119_() {
        super.m_8119_();
        this.sickenedTick();
    }

    public <T extends Mob> T m_21406_(EntityType<T> type, boolean loot) {
        return (T)this.sickenedConvertTo(type, loot);
    }

    public InteractionResult m_6071_(Player player, InteractionHand hand) {
        InteractionResult result = this.sickenedMobInteract(player, hand);
        if (result != null) {
            return result;
        }
        return InteractionResult.FAIL;
    }

    public boolean m_6785_(double dist) {
        return false;
    }

    public boolean m_147207_(MobEffectInstance effect, Entity entity) {
        return !(!this.sickenedAddEffect(effect, entity)) && (!(!super.m_147207_(effect, entity)));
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

    public boolean m_6898_(ItemStack stack) {
        return false;
    }

    public boolean m_7327_(Entity target) {
        boolean flag = super.m_7327_(target);
        if (flag) {
            this.addWitherToTarget(target);
        }
        return flag;
    }

    public void convertFrom(Mob mob) {
        if (mob instanceof Cat) {
            Cat cat = (Cat)mob;
            this.m_28464_((CatVariant)cat.m_28554_());
            this.m_28131_((DyeColor)cat.m_28166_());
            if (cat.m_21824_()) {
                this.m_7105_(true);
                this.m_21816_((UUID)cat.m_21805_());
                this.m_21051_(Attributes.f_22276_).m_22125_(new AttributeModifier("Sickened tamed mob health benefit", 1.4, AttributeModifier.Operation.MULTIPLY_BASE));
                this.m_21153_(this.m_21233_());
            }
        }
    }

    public void doExtraHandling(Mob mob) {
        if (mob instanceof Cat) {
            Cat cat = (Cat)mob;
            cat.m_28464_((CatVariant)this.m_28554_());
            cat.m_28131_((DyeColor)this.m_28166_());
            if (this.m_21824_()) {
                cat.m_7105_(true);
                cat.m_21816_((UUID)this.m_21805_());
            }
        }
    }

    public boolean m_6469_(DamageSource source, float amount) {
        if (!this.sickenedCanBeHurt(source, amount)) {
            return false;
        }
        return super.m_6469_(source, amount);
    }

    public Cat m_142606_(ServerLevel level, AgeableMob mob) {
        return null;
    }
}
