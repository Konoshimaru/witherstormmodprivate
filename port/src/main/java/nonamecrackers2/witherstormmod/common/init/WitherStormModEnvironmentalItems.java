package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModEnvironmentalItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);
    public static final Supplier<Item> TAINTED_GLASS = item("tainted_glass", WitherStormModEnvironmentalBlocks.TAINTED_GLASS);
    public static final Supplier<Item> TAINTED_LOG = item("tainted_log", WitherStormModEnvironmentalBlocks.TAINTED_LOG);
    public static final Supplier<Item> TAINTED_LEAVES = item("tainted_leaves", WitherStormModEnvironmentalBlocks.TAINTED_LEAVES);
    public static final Supplier<Item> TAINTED_DUST_BLOCK = item("tainted_dust_block", WitherStormModEnvironmentalBlocks.TAINTED_DUST_BLOCK);
    public static final Supplier<Item> TAINTED_DUST = ITEMS.register("tainted_dust", () -> new Item(new Item.Properties()));

    private static Supplier<Item> item(String name, Supplier<net.minecraft.world.level.block.Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
    private WitherStormModEnvironmentalItems() {}
}