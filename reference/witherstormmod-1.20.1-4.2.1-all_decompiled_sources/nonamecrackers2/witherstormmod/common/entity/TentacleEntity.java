/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.entity.IMultipartHurtable;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.part.TentaclePartEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMobTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.util.ConditionalLookController;
import nonamecrackers2.witherstormmod.common.util.EmptyBodyController;
import nonamecrackers2.witherstormmod.common.world.tainting.WorldTainting;
import org.jetbrains.annotations.NotNull;

public class TentacleEntity
extends Monster
implements IMultipartHurtable<TentaclePartEntity<TentacleEntity>> {
    private static final EntityDataAccessor<Boolean> DORMANT = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135035_);
    private static final EntityDataAccessor<Integer> ANIMATION_OFFSET = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<Float> XOFFSET = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> YOFFSET = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Integer> OFFSETSTEPS = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<Boolean> SHOULDWRAPY = (EntityDataAccessor<Boolean>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135035_);
    private static final EntityDataAccessor<Float> XOFFSETANIM = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> YOFFSETANIM = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> XCURL = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> YCURL = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Integer> CURLSTEPS = (EntityDataAccessor<Integer>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<Float> XCURLANIM = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> YCURLANIM = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private static final EntityDataAccessor<Float> LASTXCURLANIM = (EntityDataAccessor<Float>)(EntityDataAccessor)SynchedEntityData.m_135353_(TentacleEntity.class, EntityDataSerializers.f_135029_);
    private float xCurlAnim;
    private float yCurlAnim;
    private final TentaclePartEntity<TentacleEntity> tentacle = new TentaclePartEntity(this, new TentaclePartEntity(this, new TentaclePartEntity(this, new TentaclePartEntity(this, new TentaclePartEntity(this, 1.5f, 3f, 4, 1.5f, 1f), 1.5f, 3f, 3, 1.5f, 1f), 1.5f, 2.5f, 2, 1.5f, 1f), 1.5f, 2f, 1, 1.5f, 1f), 1.5f, 1.5f, 0, 1.5f, 1f);
    private final TentaclePartEntity<TentacleEntity> last = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)this.tentacle.getLast();
    private final TentaclePartEntity<TentacleEntity> secondLast = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)this.tentacle.getSegment(3);
    private int tentacleAnim;
    private float xRotOffsetAnim;
    private float yRotOffsetAnim;
    private int strangleTime;
    private float tentacleAnimSpeed = 1f;
    private float tentacleAnimReach = 1f;
    private int tentacleSwingTime;
    private int nextSwing;
    private int knockbackWait;
    private int awakeTime;
    private boolean canStrangle = true;
    private boolean canSwing = true;
    private StrangleGoal strangleGoal;
    private SwingGoal swingGoal;

    public TentacleEntity(EntityType<? extends TentacleEntity> type, Level world) {
        super(type, world);
        this.f_21365_ = new ConditionalLookController(this, TentacleEntity::lambda$new$0);
        this.f_19850_ = false;
    }

    protected BodyRotationControl m_7560_() {
        return new EmptyBodyController(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.m_33035_().m_22268_(Attributes.f_22276_, 80.0).m_22268_(Attributes.f_22277_, 8.0).m_22268_(Attributes.f_22279_, 0.0).m_22268_(Attributes.f_22284_, 12.0).m_22268_(Attributes.f_22282_, 1.5);
    }

    protected void m_8099_() {
        this.f_21345_.m_25352_(0, new DoNothingGoal(this));
        this.swingGoal = new SwingGoal(this);
        this.f_21345_.m_25352_(1, this.swingGoal);
        this.strangleGoal = new StrangleGoal(this);
        this.f_21345_.m_25352_(2, this.strangleGoal);
        this.f_21346_.m_25352_(0, new TargetGoal(this, Player.class, true, true));
        this.f_21346_.m_25352_(1, new TargetGoal(this, Animal.class, true, true));
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(DORMANT, Boolean.valueOf(false));
        this.f_19804_.m_135372_(ANIMATION_OFFSET, Integer.valueOf(0));
        this.f_19804_.m_135372_(XOFFSET, Float.valueOf(20f));
        this.f_19804_.m_135372_(YOFFSET, Float.valueOf(0f));
        this.f_19804_.m_135372_(OFFSETSTEPS, Integer.valueOf(0));
        this.f_19804_.m_135372_(SHOULDWRAPY, Boolean.valueOf(true));
        this.f_19804_.m_135372_(XOFFSETANIM, Float.valueOf(0f));
        this.f_19804_.m_135372_(YOFFSETANIM, Float.valueOf(0f));
        this.f_19804_.m_135372_(XCURL, Float.valueOf(1.3f));
        this.f_19804_.m_135372_(YCURL, Float.valueOf(1f));
        this.f_19804_.m_135372_(CURLSTEPS, Integer.valueOf(0));
        this.f_19804_.m_135372_(XCURLANIM, Float.valueOf(0f));
        this.f_19804_.m_135372_(YCURLANIM, Float.valueOf(0f));
        this.f_19804_.m_135372_(LASTXCURLANIM, Float.valueOf(0f));
    }

    public void m_7378_(CompoundTag compound) {
        super.m_7378_(compound);
        if (compound.m_128441_("Dormant")) {
            this.setDormant(compound.m_128471_("Dormant"));
        }
        if (compound.m_128441_("AnimOffset")) {
            this.f_19804_.m_135381_(ANIMATION_OFFSET, Integer.valueOf(compound.m_128451_("AnimOffset")));
        }
        if (compound.m_128441_("XOffset")) {
            float offset = compound.m_128457_("XOffset");
            this.f_19804_.m_135381_(XOFFSET, Float.valueOf(offset));
            this.setXOffset(offset);
        }
        if (compound.m_128441_("YOffset")) {
            float offset = compound.m_128457_("YOffset");
            this.f_19804_.m_135381_(YOFFSET, Float.valueOf(offset));
            this.setYOffset(offset);
        }
        if (compound.m_128441_("XCurl")) {
            float xCurl = compound.m_128457_("XCurl");
            this.f_19804_.m_135381_(XCURL, Float.valueOf(xCurl));
            this.setXCurl(xCurl);
        }
        if (compound.m_128441_("YCurl")) {
            float yCurl = compound.m_128457_("YCurl");
            this.f_19804_.m_135381_(YCURL, Float.valueOf(yCurl));
            this.setYCurl(yCurl);
        }
        this.nextSwing = compound.m_128451_("NextSwing");
        if (compound.m_128441_("CanStrangle")) {
            this.setCanStrangle(compound.m_128471_("CanStrangle"));
        }
        if (compound.m_128441_("CanSwing")) {
            this.setCanSwing(compound.m_128471_("CanSwing"));
        }
        if (compound.m_128441_("XCurlAnim")) {
            this.lerpCurlXTo(compound.m_128457_("XCurlAnim"), 1);
        }
        if (compound.m_128441_("YCurlAnim")) {
            this.lerpCurlYTo(compound.m_128457_("YCurlAnim"), 1);
        }
        if (compound.m_128441_("XOffsetAnim")) {
            this.lerpBaseXTo(compound.m_128457_("XOffsetAnim"), 1);
        }
        if (compound.m_128441_("YOffsetAnim")) {
            this.lerpBaseYTo(compound.m_128457_("YOffsetAnim"), 1, true);
        }
    }

    public void m_7380_(CompoundTag compound) {
        super.m_7380_(compound);
        compound.m_128379_("Dormant", this.isDormant());
        compound.m_128405_("AnimOffset", ((Integer)this.f_19804_.m_135370_(ANIMATION_OFFSET)).intValue());
        compound.m_128350_("XOffset", ((Float)this.f_19804_.m_135370_(XOFFSET)).floatValue());
        compound.m_128350_("YOffset", ((Float)this.f_19804_.m_135370_(YOFFSET)).floatValue());
        compound.m_128350_("XCurl", ((Float)this.f_19804_.m_135370_(XCURL)).floatValue());
        compound.m_128350_("YCurl", ((Float)this.f_19804_.m_135370_(YCURL)).floatValue());
        compound.m_128405_("NextSwing", this.nextSwing);
        compound.m_128379_("CanStrangle", this.canStrangle);
        compound.m_128379_("CanSwing", this.canSwing);
        compound.m_128350_("XCurlAnim", ((Float)this.f_19804_.m_135370_(XCURLANIM)).floatValue());
        compound.m_128350_("YCurlAnim", ((Float)this.f_19804_.m_135370_(YCURLANIM)).floatValue());
        compound.m_128350_("XOffsetAnim", ((Float)this.f_19804_.m_135370_(XOFFSETANIM)).floatValue());
        compound.m_128350_("YOffsetAnim", ((Float)this.f_19804_.m_135370_(YOFFSETANIM)).floatValue());
    }

    public void setDormant(boolean dormant) {
        this.f_19804_.m_135381_(DORMANT, Boolean.valueOf(dormant));
    }

    public boolean isDormant() {
        return ((Boolean)this.f_19804_.m_135370_(DORMANT)).booleanValue();
    }

    public void m_8107_() {
        super.m_8107_();
        int offsetSteps = ((Integer)this.f_19804_.m_135370_(OFFSETSTEPS)).intValue();
        if (offsetSteps > 0) {
            this.xRotOffsetAnim = this.xRotOffsetAnim + (float)Mth.m_14175_((double)((Float)this.f_19804_.m_135370_(XOFFSETANIM)).floatValue() - (double)this.xRotOffsetAnim) / (float)offsetSteps;
            this.yRotOffsetAnim = this.yRotOffsetAnim + (float)((double)((Float)this.f_19804_.m_135370_(YOFFSETANIM)).floatValue() - (double)this.yRotOffsetAnim) / (float)offsetSteps;
        }
        this.setXOffset(this.xRotOffsetAnim + this.getXOffset());
        this.setYOffset(this.yRotOffsetAnim + Mth.m_14177_(this.getYOffset()));
        if (this.strangleTime > 0) {
            this.strangleTime = this.strangleTime - 1;
            if (this.strangleTime == 0) {
                this.tentacleAnimSpeed = 1f;
            }
        }
        if (!this.isDormant()) {
            this.tentacleAnim = this.tentacleAnim + 1;
        }
        float vanillaAnim = this.f_267362_.m_267756_() - this.f_267362_.m_267731_() * 2f;
        this.m_146926_((float)Math.toDegrees((double)(Mth.m_14089_((float)(this.tentacleAnim + this.getAnimationOffset()) * 0.05f * this.tentacleAnimSpeed) + Mth.m_14089_(vanillaAnim))) * 0.05f * this.tentacleAnimReach - 90f + this.tentacle.xRotOffset);
        this.m_146922_((float)Math.toDegrees((double)(Mth.m_14031_((float)(this.tentacleAnim + this.getAnimationOffset()) * 0.06f * this.tentacleAnimSpeed) + Mth.m_14031_(vanillaAnim))) * 0.14f * this.tentacleAnimReach - 270f + this.tentacle.yRotOffset);
        int curlSteps = ((Integer)this.f_19804_.m_135370_(CURLSTEPS)).intValue();
        if (curlSteps > 0) {
            this.xCurlAnim = this.xCurlAnim + (float)((double)((Float)this.f_19804_.m_135370_(XCURLANIM)).floatValue() - (double)this.xCurlAnim) / (float)curlSteps;
            this.yCurlAnim = this.yCurlAnim + (float)TentacleEntity.wrap((double)((Float)this.f_19804_.m_135370_(YCURLANIM)).floatValue() - (double)this.yCurlAnim, ((Boolean)this.f_19804_.m_135370_(SHOULDWRAPY)).booleanValue()) / (float)curlSteps;
        }
        this.setXCurl(this.xCurlAnim + this.getXCurl());
        this.secondLast.xCurl = this.tentacle.xCurl + ((Float)this.f_19804_.m_135370_(LASTXCURLANIM)).floatValue();
        this.setYCurl(this.yCurlAnim + this.getYCurl());
        this.tentacle.tickAndO();
        this.tentacle.m_6034_(this.m_20185_(), this.m_20186_(), this.m_20189_());
        this.tentacle.m_146926_(this.m_146909_());
        this.tentacle.m_146922_(this.m_146908_());
        if (!this.m_9236_().f_46443_ && this.f_19797_ % 120 == 0) {
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$aiStep$1), new UpdateAnimationMessage(this.m_19879_(), this.tentacleAnim));
        }
        if (!this.m_21224_()) {
            if (this.canSwing()) {
                if (this.tentacleSwingTime > 0) {
                    this.tentacleSwingTime = this.tentacleSwingTime - 1;
                    if (this.tentacleSwingTime == 25) {
                        this.lerpBaseYTo(80f, 4, false);
                        this.lerpCurlYTo(-0.1f, 4);
                    }
                    if (this.tentacleSwingTime == 15 && this.m_5448_() != null) {
                        this.doSwingAnimation((Vec3)this.m_5448_().m_20182_(), 20f, 2);
                    }
                    if (this.tentacleSwingTime == 0) {
                        this.stopSwingAnimation(false);
                    }
                }
                if (this.nextSwing > 0) {
                    this.nextSwing = this.nextSwing - 1;
                }
                if (this.tentacleSwingTime > 0) {
                    this.knockbackWait = this.knockbackWait + 1;
                    LivingEntity target = this.m_5448_();
                    if (this.knockbackWait >= 35) {
                        if (target != null) {
                            if (target instanceof Player) {
                                Player player = (Player)target;
                                if (!player.m_21211_().m_41619_()) {
                                    if (player.m_21211_().m_41720_() instanceof ShieldItem) {
                                        if (!player.m_36335_().m_41519_(Items.f_42740_)) {
                                            player.m_36335_().m_41524_(Items.f_42740_, 100);
                                            this.m_9236_().m_7605_(player, (byte)30);
                                        }
                                    }
                                }
                            }
                            boolean flag = target.m_6469_((DamageSource)this.m_269291_().m_269333_(this), (float)this.m_21133_(Attributes.f_22281_) * 3.5f);
                            if (flag) {
                                target.m_147240_((double)(float)this.m_21133_(Attributes.f_22282_), this.m_20185_() - target.m_20185_(), this.m_20189_() - target.m_20189_());
                                this.m_19970_(this, target);
                                this.m_6703_(target);
                            }
                        }
                    }
                } else {
                    this.knockbackWait = 0;
                }
            }
            if (this.awakeTime > 0) {
                this.awakeTime = this.awakeTime - 1;
                if (this.awakeTime == 0) {
                    this.stopAwakeAnimation();
                }
            }
        }
    }

    private static double wrap(double f, boolean shouldWrap) {
        return shouldWrap ? Mth.m_14175_(f) : f;
    }

    public void m_5997_(double deltaX, double deltaY, double deltaZ) {
    }

    public boolean hurt(TentaclePartEntity<TentacleEntity> part, DamageSource source, float amount) {
        if (this.isDormant()) {
            if (source.m_269533_(DamageTypeTags.f_268738_)) {
                return this.reallyHurt(source, amount);
            }
            return false;
        }
        return this.reallyHurt(source, amount);
    }

    private boolean reallyHurt(DamageSource source, float amount) {
        return super.m_6469_(source, amount);
    }

    public boolean m_6469_(DamageSource source, float amount) {
        if (source.m_269533_(DamageTypeTags.f_268738_)) {
            return super.m_6469_(source, amount);
        }
        return false;
    }

    public void m_6043_() {
        this.f_20891_ = 0;
    }

    public boolean m_147207_(MobEffectInstance effect, @Nullable Entity entity) {
        return false;
    }

    public boolean m_214076_(ServerLevel level, LivingEntity entity) {
        if (!(entity instanceof Mob)) {
            return false;
        }
        Mob mob = (Mob)entity;
        if (!WorldTainting.getInstance().convertMob(mob, false)) {
            return false;
        }
        return true;
    }

    public boolean m_7301_(MobEffectInstance effect) {
        return false;
    }

    @NotNull
    public @NotNull MobType m_6336_() {
        return WitherStormModMobTypes.SICKENED;
    }

    protected float m_6431_(Pose pose, EntityDimensions size) {
        return size.f_20378_ / 2f;
    }

    public void m_5802_(BlockPos pos) {
    }

    public boolean m_6573_(Player player) {
        return false;
    }

    public boolean m_6094_() {
        return false;
    }

    public boolean m_6063_() {
        return false;
    }

    public void m_147240_(double strength, double deltaX, double deltaZ) {
    }

    public boolean isMultipartEntity() {
        return true;
    }

    public PartEntity<?>[] getParts() {
        List<TentaclePartEntity<TentacleEntity>> parts = (List<TentaclePartEntity<TentacleEntity>>)(List)Lists.newArrayList();
        parts.add(this.tentacle);
        parts.addAll((Collection)this.tentacle.getChained());
        Collections.reverse(parts);
        return (PartEntity<?>[])(PartEntity[])(PartEntity[])parts.toArray(new PartEntity[parts.size()]);
    }

    public int getAnimationOffset() {
        return ((Integer)this.f_19804_.m_135370_(ANIMATION_OFFSET)).intValue();
    }

    public void setAnimationOffset(int offset) {
        this.f_19804_.m_135381_(ANIMATION_OFFSET, Integer.valueOf(offset));
    }

    public Packet<ClientGamePacketListener> m_5654_() {
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.TRACKING_ENTITY.with(this::lambda$getAddEntityPacket$2), new UpdateAnimationMessage(this.m_19879_(), this.tentacleAnim));
        return (Packet<ClientGamePacketListener>)(Packet)super.m_5654_();
    }

    public TentaclePartEntity<TentacleEntity> getTentacle() {
        return (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)this.tentacle;
    }

    public void m_19956_(Entity entity, Entity.MoveFunction moveFunction) {
        if ((double)entity.m_20270_(this.last) < 20.0) {
            entity.m_6034_(this.last.m_20185_(), this.last.m_20186_(), this.last.m_20189_());
        } else {
            super.m_19956_(entity, moveFunction);
        }
    }

    public Vec3 m_7688_(LivingEntity entity) {
        return this.last.m_20182_();
    }

    public void m_7350_(EntityDataAccessor<?> parameter) {
        super.m_7350_((EntityDataAccessor)parameter);
        if (((EntityDataAccessor)parameter).equals(XOFFSET)) {
            this.setXOffset(this.getXOffset());
        }
        if (((EntityDataAccessor)parameter).equals(YOFFSET)) {
            this.setYOffset(this.getYOffset());
        }
        if (((EntityDataAccessor)parameter).equals(XCURL)) {
            this.setXCurl(this.getXCurl());
        }
        if (((EntityDataAccessor)parameter).equals(YCURL)) {
            this.setYCurl(this.getYCurl());
        }
        if (((EntityDataAccessor)parameter).equals(LASTXCURLANIM)) {
            this.secondLast.xCurl = this.getXCurl() + ((Float)this.f_19804_.m_135370_(LASTXCURLANIM)).floatValue();
        }
    }

    private void setXCurl(float curl) {
        this.tentacle.xCurl = curl;
        Iterator var2 = this.tentacle.getChained().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            TentaclePartEntity<TentacleEntity> part = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)var2.next();
            part.xCurl = this.tentacle.xCurl;
        }
    }

    private void setYCurl(float curl) {
        this.tentacle.yCurl = curl;
        Iterator var2 = this.tentacle.getChained().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            TentaclePartEntity<TentacleEntity> part = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)var2.next();
            part.yCurl = this.tentacle.yCurl;
        }
    }

    private void setXOffset(float rot) {
        this.tentacle.xRotOffset = rot;
        Iterator var2 = this.tentacle.getChained().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            TentaclePartEntity<TentacleEntity> part = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)var2.next();
            part.xRotOffset = this.tentacle.xRotOffset;
        }
    }

    private void setYOffset(float rot) {
        this.tentacle.yRotOffset = rot;
        Iterator var2 = this.tentacle.getChained().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            TentaclePartEntity<TentacleEntity> part = (TentaclePartEntity<TentacleEntity>)(TentaclePartEntity)(TentaclePartEntity)var2.next();
            part.yRotOffset = this.tentacle.yRotOffset;
        }
    }

    public void setSavedXCurl(float rot) {
        this.f_19804_.m_135381_(XCURL, Float.valueOf(rot));
        this.setXCurl(rot);
    }

    public void setSavedYCurl(float rot) {
        this.f_19804_.m_135381_(YCURL, Float.valueOf(rot));
        this.setYCurl(rot);
    }

    public void setSavedXOffset(float rot) {
        this.f_19804_.m_135381_(XOFFSET, Float.valueOf(rot));
        this.setXOffset(rot);
    }

    public void setSavedYOffset(float rot) {
        this.f_19804_.m_135381_(YOFFSET, Float.valueOf(rot));
        this.setYOffset(rot);
    }

    public float getXOffset() {
        return ((Float)this.f_19804_.m_135370_(XOFFSET)).floatValue();
    }

    public float getYOffset() {
        return ((Float)this.f_19804_.m_135370_(YOFFSET)).floatValue();
    }

    public float getXCurl() {
        return ((Float)this.f_19804_.m_135370_(XCURL)).floatValue();
    }

    public float getYCurl() {
        return ((Float)this.f_19804_.m_135370_(YCURL)).floatValue();
    }

    public void doSwingAttack(LivingEntity target) {
        this.tentacleSwingTime = 40;
    }

    public boolean isDoingSwingAttack() {
        return this.tentacleSwingTime > 0;
    }

    public boolean canDoSwingAttack() {
        return !(this.nextSwing > 0) && (!(this.isDoingSwingAttack()));
    }

    public void doSwingAnimation(Vec3 target, float overReach, int steps) {
        Vec3 delta = target.m_82546_(this.m_20182_());
        float atan2 = (float)Mth.m_14136_(delta.f_82479_, delta.f_82481_);
        float angle = atan2 * 57.295776f;
        this.lerpBaseYTo(-(angle + 360f - 90f + overReach + Mth.m_14177_(this.getYOffset())) % 360f, steps, false);
        this.lerpCurlTo(0.1f, 0.1f, 4);
        this.m_5496_((SoundEvent)WitherStormModSoundEvents.WHOOSH.get(), 3f, 1f);
    }

    public void stopSwingAnimation(boolean setBaseY) {
        if (setBaseY) {
            this.setYOffset(this.tentacle.yRotOffset);
            this.f_19804_.m_135381_(YOFFSET, Float.valueOf(this.tentacle.yRotOffset));
        }
        this.lerpBaseYTo(0f, 12, true);
        this.lerpCurlTo(0f, 0f, 4);
    }

    public void doDeathAnimation() {
        this.lerpCurlTo(0.3f, 0.1f, 3);
        this.lerpBaseXTo(70f, 8);
    }

    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        this.doDeathAnimation();
        this.m_20153_();
    }

    public void doAwakeAnimation() {
        this.tentacleAnimSpeed = 6f;
        this.tentacleAnimReach = 4f;
        this.lerpCurlYTo(0.05f * (float)this.f_19796_.m_188583_(), 8);
        this.awakeTime = 40;
        this.m_9236_().m_7605_(this, (byte)13);
        this.m_5496_((SoundEvent)WitherStormModSoundEvents.WHOOSH.get(), 3f, 1f);
    }

    public void doIndefiniteAwakeAnimation() {
        if (!this.m_9236_().f_46443_) {
            this.doAwakeAnimation();
        }
        this.awakeTime = 0;
        this.m_9236_().m_7605_(this, (byte)14);
    }

    public void stopAwakeAnimation() {
        this.tentacleAnimSpeed = 1f;
        this.tentacleAnimReach = 1f;
        this.lerpCurlYTo(0f, 4);
    }

    protected void m_6153_() {
        this.f_20919_ = this.f_20919_ + 1;
        if (this.f_20919_ >= 40) {
            this.m_142687_(Entity.RemovalReason.KILLED);
            for (int i = 0; i < 40; i++) {
                double d0 = this.f_19796_.m_188583_() * 0.02;
                double d1 = this.f_19796_.m_188583_() * 0.02;
                double d2 = this.f_19796_.m_188583_() * 0.02;
                this.m_9236_().m_7106_(ParticleTypes.f_123759_, this.m_20208_(0.5), this.m_20187_(), this.m_20262_(0.5), d0, d1, d2);
            }
        }
    }

    public void doStrangle() {
        this.strangleTime = 20;
        this.tentacleAnimSpeed = 15f;
        this.m_9236_().m_7605_(this, (byte)11);
    }

    public void stopStrangle() {
        this.strangleTime = 0;
        this.tentacleAnimSpeed = 1f;
        this.m_9236_().m_7605_(this, (byte)12);
    }

    public void m_7822_(byte event) {
        if (event == 11) {
            this.doStrangle();
        } else {
            if (event == 12) {
                this.stopStrangle();
            } else {
                if (event == 13) {
                    this.doAwakeAnimation();
                } else {
                    if (event == 14) {
                        this.doIndefiniteAwakeAnimation();
                    } else {
                        super.m_7822_(event);
                    }
                }
            }
        }
    }

    public void lerpBaseOffsetTo(float x, float y, int steps) {
        this.f_19804_.m_135381_(XOFFSETANIM, Float.valueOf(x));
        this.f_19804_.m_135381_(YOFFSETANIM, Float.valueOf(y));
        this.f_19804_.m_135381_(OFFSETSTEPS, Integer.valueOf(steps));
    }

    public void lerpCurlTo(float x, float y, int steps) {
        this.f_19804_.m_135381_(XCURLANIM, Float.valueOf(x));
        this.f_19804_.m_135381_(YCURLANIM, Float.valueOf(y));
        this.f_19804_.m_135381_(CURLSTEPS, Integer.valueOf(steps));
    }

    public void lerpBaseXTo(float x, int steps) {
        this.f_19804_.m_135381_(XOFFSETANIM, Float.valueOf(x));
        this.f_19804_.m_135381_(OFFSETSTEPS, Integer.valueOf(steps));
    }

    public void lerpBaseYTo(float y, int steps, boolean wrap) {
        this.f_19804_.m_135381_(YOFFSETANIM, Float.valueOf(y));
        this.f_19804_.m_135381_(OFFSETSTEPS, Integer.valueOf(steps));
        this.f_19804_.m_135381_(SHOULDWRAPY, Boolean.valueOf(wrap));
    }

    public void lerpCurlXTo(float x, int steps) {
        this.f_19804_.m_135381_(XCURLANIM, Float.valueOf(x));
        this.f_19804_.m_135381_(CURLSTEPS, Integer.valueOf(steps));
    }

    public void lerpCurlYTo(float y, int steps) {
        this.f_19804_.m_135381_(YCURLANIM, Float.valueOf(y));
        this.f_19804_.m_135381_(CURLSTEPS, Integer.valueOf(steps));
    }

    public AABB m_6921_() {
        return this.m_20191_().m_82400_(4.0);
    }

    public boolean m_6087_() {
        return false;
    }

    protected void m_6138_() {
    }

    public SpawnGroupData m_6518_(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData existing, CompoundTag data) {
        this.setSavedYOffset((float)this.f_19796_.m_188503_(360));
        this.setSavedXOffset(15f + this.f_19796_.m_188501_() * 5f);
        this.setSavedXCurl(1.25f + this.f_19796_.m_188501_() * 0.1f);
        this.setAnimationOffset(this.f_19796_.m_188503_(35) * 10000);
        return super.m_6518_(world, difficulty, reason, existing, data);
    }

    public void setCanStrangle(boolean canStrangle) {
        this.canStrangle = canStrangle;
        if (!canStrangle) {
            this.f_21345_.m_25363_(this.strangleGoal);
        } else {
            this.f_21345_.m_25363_(this.strangleGoal);
            this.f_21345_.m_25352_(2, this.strangleGoal);
        }
    }

    public boolean canStrangle() {
        return this.canStrangle;
    }

    public void setCanSwing(boolean canSwing) {
        this.canSwing = canSwing;
        if (!canSwing) {
            this.f_21345_.m_25363_(this.swingGoal);
        } else {
            this.f_21345_.m_25363_(this.swingGoal);
            this.f_21345_.m_25352_(1, this.swingGoal);
        }
    }

    public boolean canSwing() {
        return this.canSwing;
    }

    public void curlAround(Vec3 pos) {
        Vec3 delta = pos.m_82546_(this.m_20182_());
        float atan2 = (float)Mth.m_14136_(delta.f_82479_, delta.f_82481_);
        float angle = atan2 * 57.295776f;
        this.lerpBaseYTo(-(angle + 180f + this.getYOffset()), 8, false);
        this.lerpCurlTo(0.1f, 0.1f, 4);
    }

    public void stopCurlingAround() {
        this.lerpBaseYTo(0f, 8, true);
        this.lerpCurlTo(0f, 0f, 4);
    }

    public void m_141965_(ClientboundAddEntityPacket packet) {
        super.m_141965_(packet);
        PartEntity<?>[] parts = (PartEntity<?>[])(PartEntity[])this.getParts();
        for (int i = 0; i < parts.length; i++) {
            parts[i].m_20234_(1 + i + packet.m_131496_());
        }
    }

    public PushReaction m_7752_() {
        return PushReaction.IGNORE;
    }

    public boolean m_6779_(LivingEntity entity) {
        return !(!super.m_6779_(entity)) && (!(entity instanceof WitherSickened));
    }
}
