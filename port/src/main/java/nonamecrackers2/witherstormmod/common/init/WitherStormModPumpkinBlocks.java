package nonamecrackers2.witherstormmod.common.init;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PumpkinBlock;
import nonamecrackers2.witherstormmod.common.block.TaintedPumpkinBlock;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.JackOLanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
public final class WitherStormModPumpkinBlocks {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(BuiltInRegistries.BLOCK,WitherStormMod.MODID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(BuiltInRegistries.ITEM,WitherStormMod.MODID);
 public static final Supplier<Block> TAINTED_PUMPKIN=register("tainted_pumpkin",()->new TaintedPumpkinBlock(properties()));
 public static final Supplier<Block> TAINTED_CARVED_PUMPKIN=register("tainted_carved_pumpkin",()->new CarvedPumpkinBlock(properties()));
 public static final Supplier<Block> TAINTED_JACK_O_LANTERN=register("tainted_jack_o_lantern",()->new JackOLanternBlock(properties()));
 public static final Supplier<Item> TAINTED_PUMPKIN_ITEM=item("tainted_pumpkin",TAINTED_PUMPKIN);
 public static final Supplier<Item> TAINTED_CARVED_PUMPKIN_ITEM=item("tainted_carved_pumpkin",TAINTED_CARVED_PUMPKIN);
 public static final Supplier<Item> TAINTED_JACK_O_LANTERN_ITEM=item("tainted_jack_o_lantern",TAINTED_JACK_O_LANTERN);
 private static BlockBehaviour.Properties properties(){return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0F).sound(SoundType.WOOD);}
 private static Supplier<Block> register(String name,Supplier<Block> block){return BLOCKS.register(name,block);}
 private static Supplier<Item> item(String name,Supplier<Block> block){return ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties()));}
 private WitherStormModPumpkinBlocks(){}
}