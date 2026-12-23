package nonamecrackers2.witherstormmod.common.init;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.block.WitheredBeaconBlock;
import nonamecrackers2.witherstormmod.common.block.WitheredSupportBeaconBlock;
public final class WitherStormModBeaconBlocks {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(BuiltInRegistries.BLOCK,WitherStormMod.MODID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(BuiltInRegistries.ITEM,WitherStormMod.MODID);
 public static final Supplier<Block> SUPER_BEACON=BLOCKS.register("super_beacon",()->new WitheredBeaconBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0F,6.0F).sound(SoundType.METAL).noOcclusion()));
 public static final Supplier<Item> SUPER_BEACON_ITEM=ITEMS.register("super_beacon",()->new BlockItem(SUPER_BEACON.get(),new Item.Properties()));
 public static final Supplier<Block> SUPER_SUPPORT_BEACON=BLOCKS.register("super_support_beacon",()->new WitheredSupportBeaconBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0F,6.0F).sound(SoundType.METAL)));
 public static final Supplier<Item> SUPER_SUPPORT_BEACON_ITEM=ITEMS.register("super_support_beacon",()->new BlockItem(SUPER_SUPPORT_BEACON.get(),new Item.Properties()));
 private WitherStormModBeaconBlocks(){}
}
