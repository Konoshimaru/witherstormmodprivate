package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.block.StrippableLogBlock;

public final class WitherStormModWoodBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);

    public static final Supplier<Block> STRIPPED_TAINTED_LOG = pillar("stripped_tainted_log", MapColor.WOOD, 2.0F);
    public static final Supplier<Block> STRIPPED_TAINTED_WOOD = pillar("stripped_tainted_wood", MapColor.WOOD, 2.0F);
    public static final Supplier<Block> TAINTED_WOOD = BLOCKS.register("tainted_wood", () -> new StrippableLogBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD), STRIPPED_TAINTED_WOOD));

    public static final Supplier<Item> STRIPPED_TAINTED_LOG_ITEM = item("stripped_tainted_log", STRIPPED_TAINTED_LOG);
    public static final Supplier<Item> STRIPPED_TAINTED_WOOD_ITEM = item("stripped_tainted_wood", STRIPPED_TAINTED_WOOD);
    public static final Supplier<Item> TAINTED_WOOD_ITEM = item("tainted_wood", TAINTED_WOOD);

    private static Supplier<Block> pillar(String name, MapColor color, float strength) {
        return BLOCKS.register(name, () -> new RotatedPillarBlock(
            BlockBehaviour.Properties.of().mapColor(color).strength(strength).sound(SoundType.WOOD)));
    }
    private static Supplier<Item> item(String name, Supplier<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    private WitherStormModWoodBlocks() {}
}