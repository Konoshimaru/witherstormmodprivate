package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModWoodenUtilityBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);
    public static final BlockSetType TAINTED_SET = BlockSetType.register(new BlockSetType("tainted"));
    public static final WoodType TAINTED_WOOD = WoodType.register(new WoodType("tainted", TAINTED_SET));

    public static final Supplier<Block> TAINTED_DOOR = register("tainted_door", () -> new DoorBlock(woodProperties(), TAINTED_SET));
    public static final Supplier<Block> TAINTED_TRAPDOOR = register("tainted_trapdoor", () -> new TrapDoorBlock(woodProperties(), TAINTED_SET));
    public static final Supplier<Block> TAINTED_FENCE = register("tainted_fence", () -> new FenceBlock(woodProperties()));
    public static final Supplier<Block> TAINTED_FENCE_GATE = register("tainted_fence_gate", () -> new FenceGateBlock(woodProperties(), TAINTED_WOOD));
    public static final Supplier<Block> TAINTED_STAIRS = register("tainted_stairs", () -> new StairBlock(WitherStormModBlocks.TAINTED_PLANKS.get().defaultBlockState(), woodProperties()));
    public static final Supplier<Block> TAINTED_SLAB = register("tainted_slab", () -> new SlabBlock(woodProperties()));

    public static final Supplier<Item> TAINTED_DOOR_ITEM = item("tainted_door", TAINTED_DOOR);
    public static final Supplier<Item> TAINTED_TRAPDOOR_ITEM = item("tainted_trapdoor", TAINTED_TRAPDOOR);
    public static final Supplier<Item> TAINTED_FENCE_ITEM = item("tainted_fence", TAINTED_FENCE);
    public static final Supplier<Item> TAINTED_FENCE_GATE_ITEM = item("tainted_fence_gate", TAINTED_FENCE_GATE);
    public static final Supplier<Item> TAINTED_STAIRS_ITEM = item("tainted_stairs", TAINTED_STAIRS);
    public static final Supplier<Item> TAINTED_SLAB_ITEM = item("tainted_slab", TAINTED_SLAB);

    private static BlockBehaviour.Properties woodProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }
    private static Supplier<Block> register(String name, Supplier<Block> block) { return BLOCKS.register(name, block); }
    private static Supplier<Item> item(String name, Supplier<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    private WitherStormModWoodenUtilityBlocks() {}
}