/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.predicate;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.predicate.PredicateBuilder;

public class BlockPredicateBuilder
extends PredicateBuilder<BlockState, BlockPredicateBuilder> {
    private BlockPredicateBuilder(PredicateBuilder.Comparison comparison) {
        super(comparison);
    }

    public static BlockPredicateBuilder or() {
        return new BlockPredicateBuilder(PredicateBuilder.Comparison.OR);
    }

    public static BlockPredicateBuilder and() {
        return new BlockPredicateBuilder(PredicateBuilder.Comparison.AND);
    }

    public BlockPredicateBuilder isExactly(Block block) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isExactly$0 /* captured: block */);
    }

    public BlockPredicateBuilder isNotExactly(Block block) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isNotExactly$1 /* captured: block */);
    }

    public BlockPredicateBuilder isExactly(BlockState state) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isExactly$2 /* captured: state */);
    }

    public BlockPredicateBuilder isNotExactly(BlockState state) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isNotExactly$3 /* captured: state */);
    }

    public BlockPredicateBuilder isTag(TagKey<Block> tag) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isTag$4 /* captured: tag */);
    }

    public BlockPredicateBuilder isNotTag(TagKey<Block> tag) {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isNotTag$5 /* captured: tag */);
    }

    public BlockPredicateBuilder isAir() {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isAir$6);
    }

    public BlockPredicateBuilder isNotAir() {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isNotAir$7);
    }

    public BlockPredicateBuilder isNotAFluid() {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isNotAFluid$8);
    }

    public BlockPredicateBuilder isAFluid() {
        return (BlockPredicateBuilder)this.addTest(BlockPredicateBuilder::lambda$isAFluid$9);
    }
}
