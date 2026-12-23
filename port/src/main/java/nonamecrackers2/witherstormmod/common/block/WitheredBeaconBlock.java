package nonamecrackers2.witherstormmod.common.block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.stats.Stats;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStats;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
public class WitheredBeaconBlock extends BaseEntityBlock {
 public WitheredBeaconBlock(Properties properties){super(properties);}
 @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new WitheredBeaconBlockEntity(pos,state);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
  return createTickerHelper(type,WitherStormModBlockEntityTypes.SUPER_BEACON.get(),WitheredBeaconBlockEntity::serverTick);
 }
 @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
  BlockEntity be=level.getBlockEntity(pos);
  if(!(be instanceof WitheredBeaconBlockEntity beacon)) return InteractionResult.PASS;
  ItemStack held=player.getItemInHand(hand);
  if(!level.isClientSide&&!beacon.canPlayerUnlock(player))
   return InteractionResult.CONSUME;
  if(held.isEmpty()){
   if(!level.isClientSide){
    if(!player.isShiftKeyDown()&&!beacon.isEmpty()){
     ItemStack removed=beacon.takeLastItem();
     if(!removed.isEmpty()&&!player.getInventory().add(removed))player.drop(removed,false);
    }else{
     if(beacon.canPlayerUnlock(player)){NetworkHooks.openScreen((ServerPlayer)player,beacon,pos);player.awardStat(Stats.CUSTOM.get(WitherStormModStats.INTERACT_WITH_SUPER_BEACON));}
    }
   }
   return InteractionResult.sidedSuccess(level.isClientSide);
  }
  if(!level.isClientSide){ItemStack one=held.copy();one.setCount(1);if(beacon.addItem(one)){if(!player.getAbilities().instabuild)held.shrink(1);level.playSound(null,pos,SoundEvents.ITEM_PICKUP,SoundSource.BLOCKS,1.0F,1.0F);}}
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
 @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
  super.setPlacedBy(level,pos,state,placer,stack);
  if(stack.hasCustomHoverName()&&level.getBlockEntity(pos) instanceof WitheredBeaconBlockEntity beacon)
   beacon.setCustomName(stack.getHoverName());
 }
 @Override public void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
  if(!state.is(next.getBlock())){BlockEntity be=level.getBlockEntity(pos);if(be instanceof WitheredBeaconBlockEntity beacon)Containers.dropContents(level,pos,beacon);level.updateNeighbourForOutputSignal(pos,this);}
  super.onRemove(state,level,pos,next,moving);
 }
 @Override public boolean hasAnalogOutputSignal(BlockState state){return true;}
 @Override public int getAnalogOutputSignal(BlockState state,Level level,BlockPos pos){BlockEntity be=level.getBlockEntity(pos);return be instanceof WitheredBeaconBlockEntity beacon?net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromContainer(beacon):0;}
}
