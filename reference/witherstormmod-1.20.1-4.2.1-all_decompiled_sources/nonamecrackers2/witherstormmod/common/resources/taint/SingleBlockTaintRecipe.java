/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.resources.taint;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;
import nonamecrackers2.witherstormmod.common.resources.taint.TagBasedTaintRecipe;
import nonamecrackers2.witherstormmod.common.resources.taint.TaintRecipe;

public class SingleBlockTaintRecipe
extends TaintRecipe {
    private final Block block;

    public SingleBlockTaintRecipe(Block block, MobEffect effect, BlockState replacement, List<Property<?>> propertiesToCopy) {
        super(effect, replacement, propertiesToCopy);
        this.block = block;
    }

    public boolean canConvertBlock(BlockState state) {
        return state.m_60713_(this.block);
    }

    public String getName() {
        return ForgeRegistries.BLOCKS.getKey(this.block).m_135815_();
    }

    public void serializeFrom(JsonObject object) {
        object.addProperty("block", (String)ForgeRegistries.BLOCKS.getKey(this.block).toString());
    }

    public Block getBlock() {
        return this.block;
    }

    public int compareTo(TaintRecipe o) {
        return o instanceof TagBasedTaintRecipe ? 1 : 0;
    }
}
