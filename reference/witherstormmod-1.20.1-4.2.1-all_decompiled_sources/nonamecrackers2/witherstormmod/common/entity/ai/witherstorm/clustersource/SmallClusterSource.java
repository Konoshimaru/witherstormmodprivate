/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm.clustersource;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.clustersource.BlockClusterSource;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;

public class SmallClusterSource
extends BlockClusterSource {
    public SmallClusterSource() {
        super(1024);
    }

    protected void createCluster(WitherStormEntity storm) {
        int phase = storm.getPhase();
        switch (phase) {
            case 4:
                int multiClusters = 4;
                break;
            case 5:
                multiClusters = 5;
                break;
            case 6:
                multiClusters = 6;
                break;
            case 7:
                multiClusters = 8;
                break;
            default:
                multiClusters = 1;
                break;
        }
        for (int i = 0; i < multiClusters; i++) {
            super.createCluster(storm);
        }
    }

    protected float getClusterSizeRadius(WitherStormEntity storm) {
        return 1f;
    }

    protected int getClusterSearchRadius(WitherStormEntity storm) {
        return storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplier(storm.getPhase());
    }

    protected int calculateShakeTime(WitherStormEntity storm, RandomSource random) {
        return 0;
    }

    protected boolean isValidClusterBlock(WitherStormEntity storm, BlockState state) {
        return !(state.m_204336_(WitherStormModBlockTags.WITHER_STORM_BLOCK_BLACKLIST)) && (!(state.m_204336_(WitherStormModBlockTags.SMALL_CLUSTER_BLACKLIST)));
    }

    protected boolean isInvalidInitialStartBlock(WitherStormEntity storm, BlockState state) {
        return !(!state.m_204336_(WitherStormModBlockTags.LESS_FAVORABLE_BLOCKS)) && (!(storm.m_217043_().m_188500_() > 0.9));
    }

    protected int getPickupInterval(WitherStormEntity storm) {
        int phase = storm.getPhase();
        if (((Boolean)WitherStormModConfig.SERVER.constantBlackhole.get()).booleanValue()) {
            return 6;
        }
        switch (phase) {
            case 0:
            case 1:
            case 2:
            case 3:
                return 64;
            case 4:
                return 30;
            case 5:
                return 25;
            case 6:
                return 20;
            case 7:
                return 15;
            default:
                return 100;
        }
    }

    protected void onClusterAddedToWorld(WitherStormEntity storm, BlockClusterEntity cluster, BlockPos startPos, BlockState startState) {
        SoundType sound = startState.getSoundType(storm.m_9236_(), startPos, null);
        storm.m_9236_().m_5594_(null, startPos, (SoundEvent)sound.m_56775_(), SoundSource.BLOCKS, (sound.m_56773_() + 1f) / 2f, sound.m_56774_() * 0.8f);
    }

    protected boolean canUse(WitherStormEntity storm) {
        return !(storm instanceof WitherStormSegmentEntity);
    }
}
