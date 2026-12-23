package nonamecrackers2.witherstormmod.common.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.neoforge.network.NetworkHooks;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

public class WitheredPhlegmBlock extends BaseEntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public WitheredPhlegmBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        // Redstone can already be present when the block is placed; do not wait
        // for a later neighbor update to initialize the collector's state.
        if (!level.isClientSide && !oldState.is(state.getBlock()))
            updatePoweredState(state, level, pos);
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide)
            updatePoweredState(state, level, pos);
    }

    private static void updatePoweredState(BlockState state, Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), 3);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WitheredPhlegmBlockEntity(pos, state); }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof WitheredPhlegmBlockEntity phlegm && player instanceof ServerPlayer serverPlayer)
            NetworkHooks.openScreen(serverPlayer, phlegm, pos);
        return InteractionResult.CONSUME;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof WitheredPhlegmBlockEntity container)
                Containers.dropContents(level, pos, container);
            // Preserve comparator updates when the inventory block is removed.
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), WitheredPhlegmBlockEntity::serverTick);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof WitheredPhlegmBlockEntity phlegm
            ? AbstractContainerMenu.getRedstoneSignalFromContainer(phlegm) : 0;
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm)
            phlegm.setCustomName(stack.getHoverName());
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int amount = state.getValue(POWERED) ? 2 : 6;
        float radius = state.getValue(POWERED) ? 1.0F : 3.0F;
        float speed = state.getValue(POWERED) ? -0.01F : 0.1F;
        for (int i = 0; i < amount; i++) {
            double x = (random.nextDouble() * 2.0D - 1.0D) * radius;
            double y = (random.nextDouble() * 2.0D - 1.0D) * radius;
            double z = (random.nextDouble() * 2.0D - 1.0D) * radius;
            Vec3 start = Vec3.atCenterOf(pos).add(x, y, z);
            Vec3 delta = new Vec3(x, y, z).scale(speed);
            level.addParticle(WitherStormModParticleTypes.PHLEGM.get(), start.x, start.y, start.z, -delta.x, -delta.y, -delta.z);
        }
    }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof WitheredPhlegmBlockEntity phlegm) phlegm.recheckOpen();
    }

    @Override public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("description.withered_phlegm.use").withStyle(ChatFormatting.DARK_GRAY));
    }


    @Override public int getExpDrop(BlockState state, LevelReader level, RandomSource random, BlockPos pos, int fortune, int silkTouch) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof WitheredPhlegmBlockEntity phlegm ? phlegm.getStoredXp() : 0;
    }
}