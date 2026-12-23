/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.api.common.data;

import com.google.common.collect.Lists;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import nonamecrackers2.witherstormmod.common.resources.taint.SingleBlockTaintRecipe;
import nonamecrackers2.witherstormmod.common.resources.taint.TagBasedTaintRecipe;
import nonamecrackers2.witherstormmod.common.resources.taint.TaintRecipe;

public abstract class BlockTaintingRecipeProvider
implements DataProvider {
    private final List<TaintRecipe> recipes = (List<TaintRecipe>)(List)Lists.newArrayList();
    private final Path outputPath;

    public BlockTaintingRecipeProvider(PackOutput output, String modid) {
        this.outputPath = output.m_247566_(PackOutput.Target.DATA_PACK).resolve(modid).resolve("tainting/block");
    }

    protected abstract void addRecipes();

    protected void add(TaintRecipe recipe) {
        this.recipes.add(recipe);
    }

    protected void add(Block from, MobEffect effect, BlockState to, Property<?> ... propertiesToCopy) {
        this.add(new SingleBlockTaintRecipe(from, effect, to, Lists.newArrayList(propertiesToCopy)));
    }

    protected void add(Block from, MobEffect effect, BlockState to) {
        this.add((Block)from, effect, to, new Property[0]);
    }

    protected void addAndCopyAllProperties(Block from, MobEffect effect, Block to) {
        BlockState state = to.m_49966_();
        this.add((Block)from, effect, state, (Property[])state.m_61147_().toArray(BlockTaintingRecipeProvider::lambda$addAndCopyAllProperties$0));
    }

    protected void addAndCopyAllProperties(Block from, Block to) {
        BlockState state = to.m_49966_();
        this.add((Block)from, (BlockState)state, (Property[])state.m_61147_().toArray(BlockTaintingRecipeProvider::lambda$addAndCopyAllProperties$1));
    }

    protected void add(Block from, BlockState to, Property<?> ... propertiesToCopy) {
        this.add(new SingleBlockTaintRecipe(from, null, to, Lists.newArrayList(propertiesToCopy)));
    }

    protected void add(Block from, BlockState to) {
        this.add((Block)from, (BlockState)to, (Property[])new Property[0]);
    }

    protected void add(TagKey<Block> from, MobEffect effect, BlockState to, Property<?> ... propertiesToCopy) {
        this.add(new TagBasedTaintRecipe(from, effect, to, Lists.newArrayList(propertiesToCopy)));
    }

    protected void add(TagKey<Block> from, MobEffect effect, BlockState to) {
        this.add((TagKey<Block>)(TagKey)(TagKey)from, effect, to, new Property[0]);
    }

    protected void addAndCopyAllProperties(TagKey<Block> from, MobEffect effect, Block to) {
        BlockState state = to.m_49966_();
        this.add((TagKey<Block>)(TagKey)(TagKey)from, effect, state, (Property[])state.m_61147_().toArray(BlockTaintingRecipeProvider::lambda$addAndCopyAllProperties$2));
    }

    protected void add(TagKey<Block> from, BlockState to, Property<?> ... propertiesToCopy) {
        this.add(new TagBasedTaintRecipe(from, null, to, Lists.newArrayList(propertiesToCopy)));
    }

    protected void add(TagKey<Block> from, BlockState to) {
        this.add((TagKey<Block>)(TagKey)(TagKey)from, (BlockState)to, (Property[])new Property[0]);
    }

    protected void addAndCopyAllProperties(TagKey<Block> from, Block to) {
        BlockState state = to.m_49966_();
        this.add((TagKey<Block>)(TagKey)(TagKey)from, (BlockState)state, (Property[])state.m_61147_().toArray(BlockTaintingRecipeProvider::lambda$addAndCopyAllProperties$3));
    }

    public CompletableFuture<?> m_213708_(CachedOutput output) {
        this.addRecipes();
        return CompletableFuture.allOf((CompletableFuture[])this.recipes.stream().map(this::lambda$run$4 /* captured: output */).toArray(BlockTaintingRecipeProvider::lambda$run$5));
    }

    public String m_6055_() {
        return "Block tainting recipes";
    }
}
