package nonamecrackers2.witherstormmod.common.init;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.block.WitheredPhlegmBlock;
import nonamecrackers2.witherstormmod.common.block.TaintedVeinBlock;
import nonamecrackers2.witherstormmod.common.block.NonGrowableMushroomBlock;
import nonamecrackers2.witherstormmod.common.block.TaintedStatue;
public final class WitherStormModOrganicBlocks {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(BuiltInRegistries.BLOCK,WitherStormMod.MODID);
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(BuiltInRegistries.ITEM,WitherStormMod.MODID);
 public static final Supplier<Block> INFECTED_FLESH_BLOCK = register("infected_flesh_block", MapColor.COLOR_RED, 1.5F, SoundType.SLIME_BLOCK);
 public static final Supplier<Block> HARDENED_FLESH_BLOCK = register("hardened_flesh_block", MapColor.COLOR_RED, 2F, SoundType.STONE);
 public static final Supplier<Block> WITHERED_PHLEGM_BLOCK = BLOCKS.register("withered_phlegm_block", () -> new WitheredPhlegmBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5F, 6.0F).sound(SoundType.SLIME_BLOCK).randomTicks()));
 public static final Supplier<Block> TAINTED_FLESH_VEINS = BLOCKS.register("tainted_flesh_veins", () -> new TaintedVeinBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.2F).sound(SoundType.GRASS).noOcclusion().noCollission()));
 public static final Supplier<Block> TAINTED_BONE_PILE = BLOCKS.register("tainted_bone_pile", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.BONE_BLOCK)));
 public static final Supplier<Block> TAINTED_SKELETON_WALL = BLOCKS.register("tainted_skeleton_wall", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.BONE_BLOCK)));
 public static final Supplier<Block> TAINTED_SKULL_CEILING = BLOCKS.register("tainted_skull_ceiling", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.BONE_BLOCK)));
 public static final Supplier<Block> TAINTED_ZOMBIE_SITTING = BLOCKS.register("tainted_zombie_sitting", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.SLIME_BLOCK)));
 public static final Supplier<Block> TAINTED_ZOMBIE_WALL = BLOCKS.register("tainted_zombie_wall", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.SLIME_BLOCK)));
 public static final Supplier<Block> TAINTED_ZOMBIE_LYING = BLOCKS.register("tainted_zombie_lying", () -> new TaintedStatue(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.SLIME_BLOCK)));
 public static final Supplier<Block> TAINTED_MUSHROOM = BLOCKS.register("tainted_mushroom", () -> new NonGrowableMushroomBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().noOcclusion().sound(SoundType.GRASS)));
 public static final Supplier<Block> POTTED_TAINTED_MUSHROOM = BLOCKS.register("potted_tainted_mushroom", () -> new FlowerPotBlock(() -> TAINTED_MUSHROOM.get(), BlockBehaviour.Properties.of().instabreak().noOcclusion()));
 public static final Supplier<Item> INFECTED_FLESH_BLOCK_ITEM = item("infected_flesh_block", INFECTED_FLESH_BLOCK);
 public static final Supplier<Item> HARDENED_FLESH_BLOCK_ITEM = item("hardened_flesh_block", HARDENED_FLESH_BLOCK);
 public static final Supplier<Item> WITHERED_PHLEGM_BLOCK_ITEM = item("withered_phlegm_block", WITHERED_PHLEGM_BLOCK);
 public static final Supplier<Item> TAINTED_FLESH_VEINS_ITEM = item("tainted_flesh_veins", TAINTED_FLESH_VEINS);
 public static final Supplier<Item> TAINTED_BONE_PILE_ITEM = item("tainted_bone_pile", TAINTED_BONE_PILE);
 public static final Supplier<Item> TAINTED_SKELETON_WALL_ITEM = item("tainted_skeleton_wall", TAINTED_SKELETON_WALL);
 public static final Supplier<Item> TAINTED_SKULL_CEILING_ITEM = item("tainted_skull_ceiling", TAINTED_SKULL_CEILING);
 public static final Supplier<Item> TAINTED_ZOMBIE_SITTING_ITEM = item("tainted_zombie_sitting", TAINTED_ZOMBIE_SITTING);
 public static final Supplier<Item> TAINTED_ZOMBIE_WALL_ITEM = item("tainted_zombie_wall", TAINTED_ZOMBIE_WALL);
 public static final Supplier<Item> TAINTED_ZOMBIE_LYING_ITEM = item("tainted_zombie_lying", TAINTED_ZOMBIE_LYING);
 public static final Supplier<Item> TAINTED_MUSHROOM_ITEM = item("tainted_mushroom", TAINTED_MUSHROOM);
 private static Supplier<Block> register(String name,MapColor color,float strength,SoundType sound){
  return BLOCKS.register(name,()->new Block(BlockBehaviour.Properties.of().mapColor(color).strength(strength,6.0F).sound(sound)));
 }
 private static Supplier<Item> item(String name,Supplier<Block> block){return ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties()));}
 private WitherStormModOrganicBlocks(){}
}