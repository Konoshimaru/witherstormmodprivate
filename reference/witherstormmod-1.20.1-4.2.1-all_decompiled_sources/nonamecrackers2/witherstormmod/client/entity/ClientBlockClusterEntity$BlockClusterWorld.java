/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import nonamecrackers2.crackerslib.common.compat.CompatHelper;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public class ClientBlockClusterEntity$BlockClusterWorld
implements BlockAndTintGetter {
    private final Level wrapped;
    private final BlockClusterEntity cluster;

    public ClientBlockClusterEntity$BlockClusterWorld(Level wrapped, BlockClusterEntity cluster) {
        this.wrapped = wrapped;
        this.cluster = cluster;
    }

    public BlockEntity m_7702_(BlockPos pos) {
        return null;
    }

    public BlockState m_8055_(BlockPos pos) {
        BlockState state = (BlockState)this.cluster.getBlocks().get(pos.m_121996_(this.cluster.getStartPos()));
        if (state == null) {
            state = Blocks.f_50016_.m_49966_();
        }
        return state;
    }

    public FluidState m_6425_(BlockPos pos) {
        return this.m_8055_(pos).m_60819_();
    }

    public int m_141928_() {
        return this.wrapped.m_141928_();
    }

    public int m_141937_() {
        return this.wrapped.m_141937_();
    }

    public float m_7717_(Direction direction, boolean p_45523_) {
        return this.wrapped.m_7717_(direction, p_45523_);
    }

    public LevelLightEngine m_5518_() {
        return this.wrapped.m_5518_();
    }

    public int m_45524_(BlockPos pos, int skyOffset) {
        return CompatHelper.areShadersRunning() ? BlockAndTintGetter.super.m_45524_(pos, skyOffset) : 15;
    }

    public int m_45517_(LightLayer layer, BlockPos pos) {
        return CompatHelper.areShadersRunning() ? BlockAndTintGetter.super.m_45517_(layer, pos) : 15;
    }

    public int m_6171_(BlockPos pos, ColorResolver resolver) {
        return this.wrapped.m_6171_(pos, resolver);
    }
}
