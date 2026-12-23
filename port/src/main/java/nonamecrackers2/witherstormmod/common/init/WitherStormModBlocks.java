package nonamecrackers2.witherstormmod.common.init;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
public final class WitherStormModBlocks {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(BuiltInRegistries.BLOCK,WitherStormMod.MODID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(BuiltInRegistries.ITEM,WitherStormMod.MODID);
 public static final Supplier<Block> TAINTED_FLESH_BLOCK=registerCube("tainted_flesh_block",MapColor.COLOR_RED,1.5F,SoundType.SLIME_BLOCK);
 public static final Supplier<Block> TAINTED_STONE=registerCube("tainted_stone",MapColor.STONE,1.5F,SoundType.STONE);
 public static final Supplier<Block> TAINTED_DIRT=registerCube("tainted_dirt",MapColor.DIRT,0.5F,SoundType.GRAVEL);
 public static final Supplier<Block> TAINTED_SAND=BLOCKS.register("tainted_sand",()->new SandBlock(14406560,BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.SAND)));
 public static final Supplier<Block> TAINTED_COBBLESTONE=registerCube("tainted_cobblestone",MapColor.STONE,2.0F,SoundType.STONE);
 public static final Supplier<Block> TAINTED_PLANKS=registerCube("tainted_planks",MapColor.WOOD,2.0F,SoundType.WOOD);
 public static final Supplier<Block> TAINTED_SANDSTONE=registerCube("tainted_sandstone",MapColor.SAND,0.8F,SoundType.STONE);
 public static final Supplier<Block> TAINTED_CUT_SANDSTONE=registerCube("tainted_cut_sandstone",MapColor.SAND,0.8F,SoundType.STONE);
 public static final Supplier<Block> TAINTED_CHISELED_SANDSTONE=registerCube("tainted_chiseled_sandstone",MapColor.SAND,0.8F,SoundType.STONE);
 public static final Supplier<Block> TAINTED_SMOOTH_SANDSTONE=registerCube("tainted_smooth_sandstone",MapColor.SAND,2.0F,SoundType.STONE);
 public static final Supplier<Item> TAINTED_FLESH_BLOCK_ITEM=item("tainted_flesh_block",TAINTED_FLESH_BLOCK);
 public static final Supplier<Item> TAINTED_STONE_ITEM=item("tainted_stone",TAINTED_STONE);
 public static final Supplier<Item> TAINTED_DIRT_ITEM=item("tainted_dirt",TAINTED_DIRT);
 public static final Supplier<Item> TAINTED_SAND_ITEM=item("tainted_sand",TAINTED_SAND);
 public static final Supplier<Item> TAINTED_COBBLESTONE_ITEM=item("tainted_cobblestone",TAINTED_COBBLESTONE);
 public static final Supplier<Item> TAINTED_PLANKS_ITEM=item("tainted_planks",TAINTED_PLANKS);
 public static final Supplier<Item> TAINTED_SANDSTONE_ITEM=item("tainted_sandstone",TAINTED_SANDSTONE);
 public static final Supplier<Item> TAINTED_CUT_SANDSTONE_ITEM=item("tainted_cut_sandstone",TAINTED_CUT_SANDSTONE);
 public static final Supplier<Item> TAINTED_CHISELED_SANDSTONE_ITEM=item("tainted_chiseled_sandstone",TAINTED_CHISELED_SANDSTONE);
 public static final Supplier<Item> TAINTED_SMOOTH_SANDSTONE_ITEM=item("tainted_smooth_sandstone",TAINTED_SMOOTH_SANDSTONE);
 private static Supplier<Block> registerCube(String name,MapColor color,float strength,SoundType sound){return BLOCKS.register(name,()->new Block(BlockBehaviour.Properties.of().mapColor(color).strength(strength,6.0F).sound(sound)));}
 private static Supplier<Item> item(String name,Supplier<Block> block){return ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties()));}
 private WitherStormModBlocks(){}
}