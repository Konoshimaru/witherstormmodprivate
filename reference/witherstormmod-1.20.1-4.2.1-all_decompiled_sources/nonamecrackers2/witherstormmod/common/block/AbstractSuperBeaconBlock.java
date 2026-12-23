/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;

public abstract class AbstractSuperBeaconBlock
extends BaseEntityBlock {
    public AbstractSuperBeaconBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public RenderShape m_7514_(BlockState state) {
        return RenderShape.MODEL;
    }

    protected static <T extends BlockEntity> BlockEntityTicker<T> createBeaconTicker(Level level, BlockEntityType<T> type, BlockEntityType<? extends AbstractSuperBeaconBlockEntity> type1) {
        return AbstractSuperBeaconBlock.m_152132_(type, type1, AbstractSuperBeaconBlock::lambda$createBeaconTicker$0);
    }

    public void m_6402_(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
        if (stack.m_41788_()) {
            BlockEntity blockEntity = level.m_7702_(pos);
            if (blockEntity instanceof AbstractSuperBeaconBlockEntity) {
                AbstractSuperBeaconBlockEntity beacon = (AbstractSuperBeaconBlockEntity)blockEntity;
                beacon.setCustomName((Component)stack.m_41786_());
            }
        }
    }
}
