/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.goal;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.util.TractorBeamHelper;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;

public class AvoidWitherStormGoal
extends AvoidEntityGoal<WitherStormEntity> {
    private final float smallPhaseMaxDist;

    public AvoidWitherStormGoal(PathfinderMob mob, float maxDist, double walkSpeedModifier, double sprintSpeedModifier) {
        super(mob, WitherStormEntity.class, maxDist, walkSpeedModifier, sprintSpeedModifier);
        this.smallPhaseMaxDist = maxDist / 8f;
    }

    public boolean m_8036_() {
        block409: {
            AABB box = this.f_25015_.m_20191_().m_82400_((double)this.f_25017_);
            List<WitherStormEntity> storms = this.f_25015_.m_9236_().m_6443_(WitherStormEntity.class, box, this::lambda$canUse$0);
            Objects.requireNonNull(this.f_25015_);
            storms.sort(Comparator.comparingDouble(this.f_25015_::m_20280_));
            this.f_25016_ = (LivingEntity)storms.stream().findFirst().orElse(null);
            if (this.f_25016_ != null) {
                if (!((Boolean)TractorBeamHelper.isInsideTractorBeam(this.f_25015_, (WitherStormEntity)this.f_25016_, 4.0).getFirst()).booleanValue() || this.f_25015_.m_20096_()) {
                    if (WorldUtil.canSeeOrIsNotInASmallArea(this.f_25016_, this.f_25015_)) {
                        BlockPos portalPos = null;
                        if (((Boolean)WitherStormModConfig.SERVER.mobsRunIntoPortals.get()).booleanValue()) {
                            portalPos = this.getNearestLoadedBlockPos(this.f_25015_.m_20182_(), 16, Blocks.f_50142_);
                        }
                        if (((WitherStormEntity)this.f_25016_).getPhase() < 4) {
                            if (((WitherStormEntity)this.f_25016_).getPhase() != 2) {
                                if (((WitherStormEntity)this.f_25016_).getPhase() != 3) break block409;
                            }
                            if (!this.f_25015_.m_20191_().m_82400_((double)this.smallPhaseMaxDist).m_82390_((Vec3)((WitherStormEntity)this.f_25016_).m_20182_())) break block409;
                        }
                        if (!((WitherStormEntity)this.f_25016_).isDeadOrPlayingDead()) {
                            Vec3 vec3 = portalPos == null ? this.f_25015_.m_20182_().m_82546_(((WitherStormEntity)this.f_25016_).m_20182_()).m_82541_().m_82490_(16.0).m_82549_(this.f_25015_.m_20182_()) : new Vec3((double)portalPos.m_123341_() + 0.5, (double)(portalPos.m_123342_() + 1), (double)portalPos.m_123343_() + 0.5);
                            if (this.f_25018_ == null || this.f_25018_.m_77392_()) {
                                this.f_25018_ = this.f_25019_.m_26524_(vec3.f_82479_, vec3.f_82480_, vec3.f_82481_, 0);
                                this.f_25015_.m_6710_(null);
                            }
                            return !(this.f_25018_ == null);
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean m_8045_() {
        boolean flag = (this.f_25016_ == null) || ((!((Boolean)TractorBeamHelper.isInsideTractorBeam(this.f_25015_, (WitherStormEntity)this.f_25016_, 4.0).getFirst()).booleanValue()) || (!(!this.f_25015_.m_20096_())));
        return !(!super.m_8045_()) && (!(!flag));
    }

    public BlockPos getNearestLoadedBlockPos(Vec3 pos, int radius, Block block) {
        int minX = (int)pos.f_82479_ - radius;
        int minY = (int)pos.f_82480_ - 4;
        int minZ = (int)pos.f_82481_ - radius;
        int maxX = (int)pos.f_82479_ + radius;
        int maxY = (int)pos.f_82480_ + 4;
        int maxZ = (int)pos.f_82481_ + radius;
        Iterator var10 = BlockPos.m_121940_(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ)).iterator();
        while (true) {
            if (!var10.hasNext()) break;
            BlockPos blockPos = (BlockPos)var10.next();
            BlockState blockState = this.f_25015_.m_9236_().m_8055_(blockPos);
            if (blockState.m_60734_() != block) {
                continue;
            }
            return blockPos;
        }
        return null;
    }
}
