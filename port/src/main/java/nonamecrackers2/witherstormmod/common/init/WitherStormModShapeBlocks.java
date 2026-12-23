package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModShapeBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);
    public static final Supplier<Block> TAINTED_STONE_STAIRS = stairs("tainted_stone_stairs", WitherStormModBlocks.TAINTED_STONE, MapColor.STONE, 1.5F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_STONE_SLAB = slab("tainted_stone_slab", WitherStormModBlocks.TAINTED_STONE, MapColor.STONE, 1.5F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_COBBLESTONE_STAIRS = stairs("tainted_cobblestone_stairs", WitherStormModBlocks.TAINTED_COBBLESTONE, MapColor.STONE, 2F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_COBBLESTONE_SLAB = slab("tainted_cobblestone_slab", WitherStormModBlocks.TAINTED_COBBLESTONE, MapColor.STONE, 2F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_COBBLESTONE_WALL = wall("tainted_cobblestone_wall", WitherStormModBlocks.TAINTED_COBBLESTONE, MapColor.STONE, 2F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SANDSTONE_SLAB = slab("tainted_sandstone_slab", WitherStormModBlocks.TAINTED_SANDSTONE, MapColor.SAND, 0.8F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SANDSTONE_STAIRS = stairs("tainted_sandstone_stairs", WitherStormModBlocks.TAINTED_SANDSTONE, MapColor.SAND, 0.8F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SANDSTONE_WALL = wall("tainted_sandstone_wall", WitherStormModBlocks.TAINTED_SANDSTONE, MapColor.SAND, 0.8F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_CUT_SANDSTONE_SLAB = slab("tainted_cut_sandstone_slab", WitherStormModBlocks.TAINTED_CUT_SANDSTONE, MapColor.SAND, 0.8F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SMOOTH_SANDSTONE_SLAB = slab("tainted_smooth_sandstone_slab", WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE, MapColor.SAND, 2F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SMOOTH_SANDSTONE_STAIRS = stairs("tainted_smooth_sandstone_stairs", WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE, MapColor.SAND, 2F, SoundType.STONE);
    public static final Supplier<Block> TAINTED_SMOOTH_SANDSTONE_WALL = wall("tainted_smooth_sandstone_wall", WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE, MapColor.SAND, 2F, SoundType.STONE);

    public static final Supplier<Item> TAINTED_STONE_STAIRS_ITEM = item("tainted_stone_stairs", TAINTED_STONE_STAIRS);
    public static final Supplier<Item> TAINTED_STONE_SLAB_ITEM = item("tainted_stone_slab", TAINTED_STONE_SLAB);
    public static final Supplier<Item> TAINTED_COBBLESTONE_STAIRS_ITEM = item("tainted_cobblestone_stairs", TAINTED_COBBLESTONE_STAIRS);
    public static final Supplier<Item> TAINTED_COBBLESTONE_SLAB_ITEM = item("tainted_cobblestone_slab", TAINTED_COBBLESTONE_SLAB);
    public static final Supplier<Item> TAINTED_COBBLESTONE_WALL_ITEM = item("tainted_cobblestone_wall", TAINTED_COBBLESTONE_WALL);
    public static final Supplier<Item> TAINTED_SANDSTONE_SLAB_ITEM = item("tainted_sandstone_slab", TAINTED_SANDSTONE_SLAB);
    public static final Supplier<Item> TAINTED_SANDSTONE_STAIRS_ITEM = item("tainted_sandstone_stairs", TAINTED_SANDSTONE_STAIRS);
    public static final Supplier<Item> TAINTED_SANDSTONE_WALL_ITEM = item("tainted_sandstone_wall", TAINTED_SANDSTONE_WALL);
    public static final Supplier<Item> TAINTED_CUT_SANDSTONE_SLAB_ITEM = item("tainted_cut_sandstone_slab", TAINTED_CUT_SANDSTONE_SLAB);
    public static final Supplier<Item> TAINTED_SMOOTH_SANDSTONE_SLAB_ITEM = item("tainted_smooth_sandstone_slab", TAINTED_SMOOTH_SANDSTONE_SLAB);
    public static final Supplier<Item> TAINTED_SMOOTH_SANDSTONE_STAIRS_ITEM = item("tainted_smooth_sandstone_stairs", TAINTED_SMOOTH_SANDSTONE_STAIRS);
    public static final Supplier<Item> TAINTED_SMOOTH_SANDSTONE_WALL_ITEM = item("tainted_smooth_sandstone_wall", TAINTED_SMOOTH_SANDSTONE_WALL);

    private static Supplier<Block> stairs(String name, Supplier<Block> base, MapColor color, float strength, SoundType sound) {
        return BLOCKS.register(name, () -> new StairBlock(base.get().defaultBlockState(),
            BlockBehaviour.Properties.of().mapColor(color).strength(strength, 6.0F).sound(sound)));
    }
    private static Supplier<Block> slab(String name, Supplier<Block> base, MapColor color, float strength, SoundType sound) {
        return BLOCKS.register(name, () -> new SlabBlock(
            BlockBehaviour.Properties.of().mapColor(color).strength(strength, 6.0F).sound(sound)));
    }
    private static Supplier<Block> wall(String name, Supplier<Block> base, MapColor color, float strength, SoundType sound) {
        return BLOCKS.register(name, () -> new WallBlock(
            BlockBehaviour.Properties.of().mapColor(color).strength(strength, 6.0F).sound(sound)));
    }
    private static Supplier<Item> item(String name, Supplier<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    private WitherStormModShapeBlocks() {}
}