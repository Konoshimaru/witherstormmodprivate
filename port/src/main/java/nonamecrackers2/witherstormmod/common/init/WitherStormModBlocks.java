package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);

    public static final Supplier<Block> TAINTED_FLESH_BLOCK = BLOCKS.register(
        "tainted_flesh_block",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .strength(1.5F, 6.0F)
            .sound(SoundType.SLIME))
    );

    public static final Supplier<Item> TAINTED_FLESH_BLOCK_ITEM = ITEMS.register(
        "tainted_flesh_block",
        () -> new BlockItem(TAINTED_FLESH_BLOCK.get(), new Item.Properties())
    );

    private WitherStormModBlocks() {
    }
}
