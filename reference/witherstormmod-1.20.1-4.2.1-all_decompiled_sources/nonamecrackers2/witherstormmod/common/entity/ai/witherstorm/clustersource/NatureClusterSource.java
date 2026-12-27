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

public class NatureClusterSource
extends BlockClusterSource {
    public NatureClusterSource() {
        super(256);
    }

    protected boolean shouldntCountToConsumedEntities(WitherStormEntity storm) {
        return true;
    }

    protected void createCluster(WitherStormEntity storm) {
        int phase = storm.getPhase();
        switch (phase) {
            case 0:
                int multiClusters = 4;
                break;
            case 1:
                multiClusters = 6;
                break;
            case 2:
                multiClusters = 8;
                break;
            default:
                multiClusters = 10;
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
        if (storm.getPhase() <= 3) {
            return storm.entityConsumptionRadiusHunch() + 12;
        }
        return storm.getEntityConsumptionRadius() * storm.phaseRadiusMultiplierNature(storm.getPhase());
    }

    protected int calculateShakeTime(WitherStormEntity storm, RandomSource random) {
        int phase = storm.getPhase();
        switch (phase) {
            case 0:
                return 20 + storm.m_217043_().m_188503_(10);
            case 1:
                return 15 + storm.m_217043_().m_188503_(10);
            case 2:
                return 10 + storm.m_217043_().m_188503_(10);
            case 3:
                return 5 + storm.m_217043_().m_188503_(5);
            default:
                return 0;
        }
    }

    protected boolean isValidClusterBlock(WitherStormEntity storm, BlockState state) {
        return !(state.m_204336_(WitherStormModBlockTags.WITHER_STORM_BLOCK_BLACKLIST)) && (!(!state.m_204336_(WitherStormModBlockTags.NATURE_CLUSTER_WHITELIST)));
    }

    protected int getPickupInterval(WitherStormEntity storm) {
        int phase = storm.getPhase();
        if (((Boolean)WitherStormModConfig.SERVER.constantBlackhole.get()).booleanValue()) {
            return 1;
        }
        switch (phase) {
            case 0:
                return 60;
            case 1:
                return 40;
            case 2:
                return 20;
            case 3:
                return 15;
            case 4:
                return 30;
            case 5:
                return 24;
            case 6:
                return 16;
            case 7:
                return 12;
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
