package nonamecrackers2.witherstormmod.common.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public class WitheredPhlegmBlock extends BaseEntityBlock {
   private static final MapCodec<WitheredPhlegmBlock> CODEC = simpleCodec(WitheredPhlegmBlock::new);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   @Override
   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public WitheredPhlegmBlock(Properties properties) {
      super(properties.noOcclusion());
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(POWERED);
   }

   @Override
   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      boolean powered = level.hasNeighborSignal(pos);
      if (powered != state.getValue(POWERED)) {
         level.setBlock(pos, state.setValue(POWERED, powered), 3);
      }
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
         Player player, BlockHitResult hit) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      }
      if (level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm) {
         if (player.isShiftKeyDown()) {
            int storedXp = phlegm.takeStoredXp();
            if (storedXp > 0) {
               player.giveExperiencePoints(storedXp);
               player.displayClientMessage(
                  Component.translatable("message.witherstormmod.phlegm_xp_withdrawn", storedXp), true);
               return InteractionResult.CONSUME;
            }
         }
         player.openMenu(phlegm);
      }
      return InteractionResult.CONSUME;
   }

   @Override
   protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
         Player player, InteractionHand hand, BlockHitResult hit) {
      if (!level.isClientSide && level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm) {
         player.openMenu(phlegm);
      }
      return ItemInteractionResult.sidedSuccess(level.isClientSide);
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (stack.has(DataComponents.CUSTOM_NAME) && level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm) {
         phlegm.applyComponentsFromItemStack(stack);
      }
   }

   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (state.getValue(POWERED)) {
         spawnPhlegmParticles(level, pos, random, 2, 1.0F, -0.01F);
      } else {
         spawnPhlegmParticles(level, pos, random, 6, 3.0F, 0.1F);
      }
   }

   private static void spawnPhlegmParticles(Level level, BlockPos pos, RandomSource random,
         int amount, float radius, float speed) {
      Vec3 center = Vec3.atCenterOf(pos);
      for (int i = 0; i < amount; i++) {
         double x = (random.nextFloat() * 2.0D - 1.0D) * radius;
         double y = (random.nextFloat() * 2.0D - 1.0D) * radius;
         double z = (random.nextFloat() * 2.0D - 1.0D) * radius;
         Vec3 start = center.add(x, y, z);
         Vec3 velocity = new Vec3(x, y, z).scale(speed);
         level.addParticle(WitherStormModParticleTypes.PHLEGM.get(),
            start.x, start.y, start.z, -velocity.x, -velocity.y, -velocity.z);
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context,
         List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("description.withered_phlegm.use")
         .withStyle(ChatFormatting.DARK_GRAY));
      tooltip.add(Component.translatable("description.withered_phlegm.withdraw_xp")
         .withStyle(ChatFormatting.DARK_GRAY));
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm) {
         phlegm.recheckOpeners();
      }
   }

   @Override
   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WitheredPhlegmBlockEntity phlegm) {
         Containers.dropContents(level, pos, phlegm);
         level.updateNeighbourForOutputSignal(pos, this);
      }
      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   @Override
   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new WitheredPhlegmBlockEntity(pos, state);
   }

   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide ? null
         : createTickerHelper(type, WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(),
            WitheredPhlegmBlockEntity::serverTick);
   }

   @Override
   public int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos,
         BlockEntity blockEntity, Entity breaker, ItemStack tool) {
      return blockEntity instanceof WitheredPhlegmBlockEntity phlegm
         ? Math.max(0, phlegm.getStoredXp()) : 0;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   @Override
   protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
   }

}
