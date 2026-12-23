package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

public final class WitherStormModUtilityBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);
    private static final varProperties PROPERTIES = new varProperties();

    public static final Supplier<Block> TAINTED_GLASS_PANE = register("tainted_glass_pane", () -> new IronBarsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
    public static final Supplier<Block> TAINTED_TORCH = register("tainted_torch", () -> new TorchBlock(BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(state -> 14), ParticleTypes.FLAME));
    public static final Supplier<Block> TAINTED_WALL_TORCH = register("tainted_wall_torch", () -> new WallTorchBlock(BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(state -> 14).lootFrom(TAINTED_TORCH), ParticleTypes.FLAME));
    public static final Supplier<Block> TAINTED_STONE_BUTTON = register("tainted_stone_button", () -> new ButtonBlock(BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), WitherStormModWoodenUtilityBlocks.TAINTED_SET, 20, true));
    public static final Supplier<Block> TAINTED_STONE_PRESSURE_PLATE = register("tainted_stone_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), WitherStormModWoodenUtilityBlocks.TAINTED_SET));
    public static final Supplier<Block> TAINTED_BUTTON = register("tainted_button", () -> new ButtonBlock(BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), WitherStormModWoodenUtilityBlocks.TAINTED_SET, 30, true));
    public static final Supplier<Block> TAINTED_PRESSURE_PLATE = register("tainted_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.of().noCollission().strength(0.5F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY), WitherStormModWoodenUtilityBlocks.TAINTED_SET));

    public static final Supplier<Item> TAINTED_GLASS_PANE_ITEM = item("tainted_glass_pane", TAINTED_GLASS_PANE);
    public static final Supplier<Item> TAINTED_TORCH_ITEM = item("tainted_torch", TAINTED_TORCH);
    public static final Supplier<Item> TAINTED_STONE_BUTTON_ITEM = item("tainted_stone_button", TAINTED_STONE_BUTTON);
    public static final Supplier<Item> TAINTED_STONE_PRESSURE_PLATE_ITEM = item("tainted_stone_pressure_plate", TAINTED_STONE_PRESSURE_PLATE);
    public static final Supplier<Item> TAINTED_BUTTON_ITEM = item("tainted_button", TAINTED_BUTTON);
    public static final Supplier<Item> TAINTED_PRESSURE_PLATE_ITEM = item("tainted_pressure_plate", TAINTED_PRESSURE_PLATE);

    private static Supplier<Block> register(String name, Supplier<Block> block) { return BLOCKS.register(name, block); }
    private static Supplier<Item> item(String name, Supplier<Block> block) { return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties())); }
    private static final class varProperties {}
    private WitherStormModUtilityBlocks() {}
}