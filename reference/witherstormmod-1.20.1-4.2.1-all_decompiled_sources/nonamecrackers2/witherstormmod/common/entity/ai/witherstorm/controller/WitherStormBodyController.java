/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.controller;

import java.util.Iterator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.PlayDeadManager;
import nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.head.AdditionalHead;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;

public class WitherStormBodyController
extends BodyRotationControl {
    protected final WitherStormEntity storm;
    protected float maxRotSpeed;
    protected boolean hasWanted;
    protected double wantedX;
    protected double wantedZ;
    protected int headStableTime;
    protected float lastStableYHeadRot;

    public WitherStormBodyController(WitherStormEntity storm) {
        super(storm);
        this.storm = storm;
    }

    public void m_8121_() {
        if (!this.storm.m_9236_().f_46443_) {
            if (!this.storm.m_21525_()) {
                if (!this.storm.isDeadOrPlayingDead()) {
                    boolean ultimateTargetInUseBySegment = this.storm.getUltimateTarget() == null ? false : this.storm.targetInUseBySegment((Entity)this.storm.getUltimateTarget());
                    boolean ultimateTargetInUseByHeads = this.storm.getUltimateTarget() == null ? false : this.storm.alreadyATarget((Entity)this.storm.getUltimateTarget(), false);
                    FormidibombEntity formidibomb = this.storm.getFormidibomb();
                    boolean formidibombNearby = this.storm.isNearbyTickingFormidibomb();
                    if (this.storm.getPhase() > 3) {
                        if (!ultimateTargetInUseBySegment) {
                            if (!ultimateTargetInUseByHeads) {
                                if (!formidibombNearby) {
                                    if (this.storm.shouldRotateTowardsUltimateTarget()) {
                                        Vec3 pos = this.storm.getUltimateTargetPos();
                                        if (pos != null) {
                                            this.setBodyAt(pos.m_7096_(), pos.m_7094_(), ((Double)WitherStormModConfig.SERVER.rotationSpeed.get()).floatValue());
                                        }
                                        if (this.hasWanted) {
                                            this.storm.f_20883_ = this.rotateTowards(this.storm.f_20883_, this.getYRotD(), this.maxRotSpeed);
                                            this.m_24881_();
                                        }
                                    }
                                }
                            }
                        } else {
                            if (formidibombNearby) {
                                this.setBodyAt(formidibomb.m_20185_(), formidibomb.m_20189_(), 0.1f);
                                if (this.hasWanted) {
                                    this.storm.f_20883_ = this.rotateTowards(this.storm.f_20883_, this.getYRotD(), this.maxRotSpeed);
                                    this.m_24881_();
                                }
                            }
                        }
                    } else {
                        boolean flag = true;
                        Iterator var6 = this.storm.getHeadManager().getOtherHeads().iterator();
                        while (true) {
                            if (!var6.hasNext()) break;
                            AdditionalHead head = (AdditionalHead)var6.next();
                            if (head.getTarget() != null) {
                                flag = false;
                                break;
                            }
                        }
                        if (flag && this.storm.m_5448_() == null && this.m_24884_()) {
                            Vec3 pos = this.storm.getUltimateTargetPos();
                            if (pos != null) {
                                this.setBodyAt(pos.m_7096_(), pos.m_7094_(), 5f);
                            }
                            if (this.hasWanted) {
                                this.storm.f_20883_ = this.rotateTowards(this.storm.f_20883_, this.getYRotD(), this.maxRotSpeed);
                                this.m_24881_();
                            }
                        } else {
                            super.m_8121_();
                        }
                    }
                }
            }
            if (this.storm.canFallOnBack()) {
                if (this.storm.getPlayDeadManager().getState() == PlayDeadManager.State.PLAYING_DEAD) {
                    if (this.storm.xBodyRot < 90f) {
                        this.storm.xBodyRot = this.storm.xBodyRot + (this.storm.xBodyRot * 0.04f + 0.05f);
                    }
                    if (this.storm.xBodyRot > 90f) {
                        this.storm.xBodyRot = 90f;
                        this.storm.onFallOnBack();
                    }
                } else {
                    if (!this.storm.isPlayingDead()) {
                        WitherStormEntity var1 = this.storm;
                        (var1.xBodyRot = var1.xBodyRot + (-this.storm.xBodyRot * 0.015f - 0.02f));
                        if (this.storm.xBodyRot < 0f) {
                            this.storm.xBodyRot = 0f;
                        }
                    }
                }
            }
            UpdateBodyRotMessage message = new UpdateBodyRotMessage(this.storm);
            ResourceKey<Level> dimension = (ResourceKey<Level>)(ResourceKey)this.storm.m_9236_().m_46472_();
            WitherStormModPacketHandlers.MAIN.send(PacketDistributor.DIMENSION.with(WitherStormBodyController::lambda$clientTick$0 /* captured: dimension */), message);
        }
    }

    private void setBodyAt(double x, double z, float speed) {
        this.wantedX = x;
        this.wantedZ = z;
        this.maxRotSpeed = speed;
        this.hasWanted = true;
    }

    protected void m_24881_() {
        this.storm.f_20885_ = Mth.m_14094_(this.storm.f_20885_, this.storm.f_20883_, (float)this.storm.m_8085_());
    }

    protected float rotateTowards(float yRot, float newYRot, float speed) {
        float f = Mth.m_14118_(yRot, newYRot);
        float f1 = Mth.m_14036_(f, -speed, speed);
        return yRot + f1;
    }

    protected float getYRotD() {
        double d0 = this.wantedX - this.storm.m_20185_();
        double d1 = this.wantedZ - this.storm.m_20189_();
        return (float)(Mth.m_14136_(d1, d0) * 57.2957763671875) - 90f;
    }

    protected boolean m_24884_() {
        double d0 = this.storm.m_20185_() - this.storm.f_19854_;
        double d1 = this.storm.m_20189_() - this.storm.f_19856_;
        return d0 * d0 + d1 * d1 > 2.500000277905201e-7;
    }
}
