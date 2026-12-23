package nonamecrackers2.witherstormmod.common.block;
import net.minecraft.core.BlockPos;import net.minecraft.world.level.Level;import net.minecraft.world.level.block.BaseEntityBlock;import net.minecraft.world.level.block.RenderShape;import net.minecraft.world.level.block.entity.BlockEntity;import net.minecraft.world.level.block.entity.BlockEntityTicker;import net.minecraft.world.level.block.entity.BlockEntityType;import net.minecraft.world.level.block.state.BlockState;import nonamecrackers2.witherstormmod.common.blockentity.WitheredSupportBeaconBlockEntity;import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
public class WitheredSupportBeaconBlock extends BaseEntityBlock{
 public WitheredSupportBeaconBlock(Properties p){super(p.noOcclusion());}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new WitheredSupportBeaconBlockEntity(p,s);}
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,WitherStormModBlockEntityTypes.WITHERED_SUPPORT_BEACON.get(),WitheredSupportBeaconBlockEntity::serverTick);}
}