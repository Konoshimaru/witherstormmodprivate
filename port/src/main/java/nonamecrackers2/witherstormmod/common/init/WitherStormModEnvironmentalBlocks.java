package nonamecrackers2.witherstormmod.common.init;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import nonamecrackers2.witherstormmod.common.block.TaintedDustBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.block.StrippableLogBlock;

public final class WitherStormModEnvironmentalBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(BuiltInRegistries.BLOCK, WitherStormMod.MODID);

    public static final Supplier<Block> TAINTED_GLASS = BLOCKS.register("tainted_glass",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
            .strength(0.3F).sound(SoundType.GLASS).noOcclusion()));

    public static final Supplier<Block> TAINTED_LOG = BLOCKS.register("tainted_log",
        () -> new StrippableLogBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
            .strength(2.0F).sound(SoundType.WOOD), WitherStormModWoodBlocks.STRIPPED_TAINTED_LOG));

    public static final Supplier<Block> TAINTED_LEAVES = BLOCKS.register("tainted_leaves",
        () -> new TaintedLeavesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
            .strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final Supplier<Block> TAINTED_DUST = BLOCKS.register("tainted_dust", () -> new TaintedDustBlock(BlockBehaviour.Properties.of().noCollission().instabreak().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final Supplier<Block> TAINTED_DUST_BLOCK = BLOCKS.register("tainted_dust_block",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
            .strength(0.5F).sound(SoundType.SAND)));

    private WitherStormModEnvironmentalBlocks() {
    }

    private static final class TaintedLeavesBlock extends LeavesBlock {
        private TaintedLeavesBlock(BlockBehaviour.Properties properties) {
            super(properties);
        }

        @Override
        public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return 20;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return 5;
        }
    }
}