package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModSignBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);
    public static final Supplier<Block> TAINTED_SIGN = BLOCKS.register("tainted_sign",
        () -> new StandingSignBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(1.0F).sound(SoundType.WOOD), WitherStormModWoodenUtilityBlocks.TAINTED_WOOD));
    public static final Supplier<Block> TAINTED_WALL_SIGN = BLOCKS.register("tainted_wall_sign",
        () -> new WallSignBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(1.0F).sound(SoundType.WOOD).dropsLike(TAINTED_SIGN.get()), WitherStormModWoodenUtilityBlocks.TAINTED_WOOD));
    public static final Supplier<Item> TAINTED_SIGN_ITEM = ITEMS.register("tainted_sign",
        () -> new SignItem(new Item.Properties().stacksTo(16), TAINTED_SIGN.get(), TAINTED_WALL_SIGN.get()));

    public static final Supplier<Block> TAINTED_HANGING_SIGN = BLOCKS.register("tainted_hanging_sign",
        () -> new CeilingHangingSignBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(1.0F).sound(SoundType.WOOD), WitherStormModWoodenUtilityBlocks.TAINTED_WOOD));
    public static final Supplier<Block> TAINTED_WALL_HANGING_SIGN = BLOCKS.register("tainted_wall_hanging_sign",
        () -> new WallHangingSignBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().strength(1.0F).sound(SoundType.WOOD).dropsLike(TAINTED_HANGING_SIGN.get()), WitherStormModWoodenUtilityBlocks.TAINTED_WOOD));
    public static final Supplier<Item> TAINTED_HANGING_SIGN_ITEM = ITEMS.register("tainted_hanging_sign",
        () -> new HangingSignItem(new Item.Properties().stacksTo(16), TAINTED_HANGING_SIGN.get(), TAINTED_WALL_HANGING_SIGN.get()));
    private WitherStormModSignBlocks() {}
}