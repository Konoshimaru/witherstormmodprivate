/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import nonamecrackers2.witherstormmod.common.block.AbstractSuperBeaconBlock;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

public class SuperSupportBeaconBlock
extends AbstractSuperBeaconBlock {
    private static final VoxelShape SHAPE = Shapes.m_83113_(Block.m_49796_(3.0, 4.0, 3.0, 13.0, 14.0, 13.0), Shapes.m_83113_(Block.m_49796_(0.0, 0.0, 0.0, 16.0, 3.0, 16.0), Block.m_49796_(2.0, 3.0, 2.0, 14.0, 4.0, 14.0), BooleanOp.f_82695_), BooleanOp.f_82695_);

    public SuperSupportBeaconBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public AbstractSuperBeaconBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SuperSupportBeaconBlockEntity(pos, state);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> m_142354_(Level level, BlockState state, BlockEntityType<T> type) {
        return (BlockEntityTicker<T>)(BlockEntityTicker)SuperSupportBeaconBlock.createBeaconTicker(level, type, (BlockEntityType)WitherStormModBlockEntityTypes.SUPER_SUPPORT_BEACON.get());
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        if (level.f_46443_) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity entity = level.m_7702_(pos);
        if (entity instanceof SuperSupportBeaconBlockEntity) {
            SuperSupportBeaconBlockEntity beacon = (SuperSupportBeaconBlockEntity)entity;
            SuperBeaconBlockEntity connected = beacon.getConnectedBeaconEntity();
            if (connected == null || !connected.isDoingResummonAnimation()) {
                player.m_5893_(beacon);
            }
        }
        return InteractionResult.CONSUME;
    }
}
