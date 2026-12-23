/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.data.loot;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

public class WitherStormModBlockLootProvider
extends BlockLootSubProvider {
    private static final Set<Item> EXPLOSION_RESISTANT = (Set<Item>)(Set)Set.of((Item)WitherStormModItems.FORMIDIBOMB.get(), (Item)WitherStormModItems.INFECTED_FLESH_BLOCK.get(), (Item)WitherStormModItems.SUPER_BEACON.get(), (Item)WitherStormModItems.SUPER_SUPPORT_BEACON.get(), (Item)WitherStormModItems.SUPER_TNT.get());

    public WitherStormModBlockLootProvider() {
        super(EXPLOSION_RESISTANT, FeatureFlags.f_244280_.m_247355_());
    }

    protected void m_245660_() {
        this.m_245724_((Block)WitherStormModBlocks.FIREWORK_BUNDLE.get());
        this.m_245724_((Block)WitherStormModBlocks.FORMIDIBOMB.get());
        this.m_245724_((Block)WitherStormModBlocks.INFECTED_FLESH_BLOCK.get());
        this.m_246535_((Block)WitherStormModBlocks.POTTED_TAINTED_MUSHROOM.get());
        this.m_245724_((Block)WitherStormModBlocks.SUPER_BEACON.get());
        this.m_245724_((Block)WitherStormModBlocks.SUPER_SUPPORT_BEACON.get());
        this.m_245724_((Block)WitherStormModBlocks.SUPER_TNT.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_BONE_PILE.get(), this::createTaintedSkullRemainsTable);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_BUTTON.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_SLAB.get(), WitherStormModBlockLootProvider::lambda$generate$0 /* captured: this */);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_STAIRS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_WALL.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_DOOR.get(), WitherStormModBlockLootProvider::lambda$generate$1 /* captured: this */);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_DUST_BLOCK.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_DUST.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_FENCE_GATE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_FENCE.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_FLESH_VEINS.get(), this::lambda$generate$2);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get());
        this.m_245644_((Block)WitherStormModBlocks.TAINTED_GLASS_PANE.get());
        this.m_245644_((Block)WitherStormModBlocks.TAINTED_GLASS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_JACK_O_LANTERN.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_LEAVES.get(), WitherStormModBlockLootProvider::lambda$generate$3 /* captured: this */);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_LOG.get());
        this.m_245724_((Block)WitherStormModBlocks.STRIPPED_TAINTED_LOG.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_TORCH.get());
        this.m_247577_((Block)WitherStormModBlocks.TAINTED_WALL_TORCH.get(), (LootTable.Builder)this.m_247033_((ItemLike)WitherStormModBlocks.TAINTED_TORCH.get()));
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_MUSHROOM.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_PLANKS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_PRESSURE_PLATE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_PUMPKIN.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SAND.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SANDSTONE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SANDSTONE_STAIRS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SANDSTONE_SLAB.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SANDSTONE_WALL.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_CUT_SANDSTONE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_CUT_SANDSTONE_SLAB.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_CHISELED_SANDSTONE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_STAIRS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_SLAB.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_WALL.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_DIRT.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_SKELETON_WALL.get(), this::createTaintedSkullRemainsTable);
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_SKULL_CEILING.get(), this::createTaintedSkullRemainsTable);
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_SLAB.get(), WitherStormModBlockLootProvider::lambda$generate$4 /* captured: this */);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_STAIRS.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_STONE.get(), this::lambda$generate$5);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_STONE_BUTTON.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_STONE_PRESSURE_PLATE.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_STONE_SLAB.get(), WitherStormModBlockLootProvider::lambda$generate$6 /* captured: this */);
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_STONE_STAIRS.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_TRAPDOOR.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_WOOD.get());
        this.m_245724_((Block)WitherStormModBlocks.STRIPPED_TAINTED_WOOD.get());
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get(), this::createTaintedZombieRemainsTable);
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_SITTING.get(), this::createTaintedZombieRemainsTable);
        this.m_246481_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_WALL.get(), this::createTaintedZombieRemainsTable);
        this.m_245724_((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get());
        this.m_245724_((Block)WitherStormModBlocks.TAINTED_SIGN.get());
    }

    protected Iterable<Block> getKnownBlocks() {
        List<Block> list = (List<Block>)(List)Lists.newArrayList();
        list.add((Block)WitherStormModBlocks.FIREWORK_BUNDLE.get());
        list.add((Block)WitherStormModBlocks.FORMIDIBOMB.get());
        list.add((Block)WitherStormModBlocks.INFECTED_FLESH_BLOCK.get());
        list.add((Block)WitherStormModBlocks.POTTED_TAINTED_MUSHROOM.get());
        list.add((Block)WitherStormModBlocks.SUPER_BEACON.get());
        list.add((Block)WitherStormModBlocks.SUPER_SUPPORT_BEACON.get());
        list.add((Block)WitherStormModBlocks.SUPER_TNT.get());
        list.add((Block)WitherStormModBlocks.TAINTED_BONE_PILE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_BUTTON.get());
        list.add((Block)WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get());
        list.add((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_STAIRS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_COBBLESTONE_WALL.get());
        list.add((Block)WitherStormModBlocks.TAINTED_COBBLESTONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_DOOR.get());
        list.add((Block)WitherStormModBlocks.TAINTED_DUST_BLOCK.get());
        list.add((Block)WitherStormModBlocks.TAINTED_DUST.get());
        list.add((Block)WitherStormModBlocks.TAINTED_FENCE_GATE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_FENCE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_FLESH_VEINS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get());
        list.add((Block)WitherStormModBlocks.TAINTED_GLASS_PANE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_GLASS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_JACK_O_LANTERN.get());
        list.add((Block)WitherStormModBlocks.TAINTED_LEAVES.get());
        list.add((Block)WitherStormModBlocks.TAINTED_LOG.get());
        list.add((Block)WitherStormModBlocks.STRIPPED_TAINTED_LOG.get());
        list.add((Block)WitherStormModBlocks.TAINTED_MUSHROOM.get());
        list.add((Block)WitherStormModBlocks.TAINTED_TORCH.get());
        list.add((Block)WitherStormModBlocks.TAINTED_WALL_TORCH.get());
        list.add((Block)WitherStormModBlocks.TAINTED_PLANKS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_PRESSURE_PLATE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_PUMPKIN.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SAND.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SANDSTONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SANDSTONE_STAIRS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SANDSTONE_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SANDSTONE_WALL.get());
        list.add((Block)WitherStormModBlocks.TAINTED_CUT_SANDSTONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_CUT_SANDSTONE_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_CHISELED_SANDSTONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_STAIRS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_WALL.get());
        list.add((Block)WitherStormModBlocks.TAINTED_DIRT.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SKELETON_WALL.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SKULL_CEILING.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STAIRS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STONE_BUTTON.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STONE_PRESSURE_PLATE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STONE_SLAB.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STONE_STAIRS.get());
        list.add((Block)WitherStormModBlocks.TAINTED_STONE.get());
        list.add((Block)WitherStormModBlocks.TAINTED_TRAPDOOR.get());
        list.add((Block)WitherStormModBlocks.TAINTED_WOOD.get());
        list.add((Block)WitherStormModBlocks.STRIPPED_TAINTED_WOOD.get());
        list.add((Block)WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get());
        list.add((Block)WitherStormModBlocks.TAINTED_ZOMBIE_SITTING.get());
        list.add((Block)WitherStormModBlocks.TAINTED_ZOMBIE_WALL.get());
        list.add((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get());
        list.add((Block)WitherStormModBlocks.TAINTED_SIGN.get());
        return (Iterable<Block>)(Iterable)list;
    }

    protected LootTable.Builder createTaintedSkullRemainsTable(Block block) {
        return LootTable.m_79147_().m_79161_((LootPool.Builder)this.m_247733_(block, LootPool.m_79043_().m_165133_(ConstantValue.m_165692_(2f)).m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.TAINTED_DUST.get()).m_79078_(SetItemCountFunction.m_165412_(ConstantValue.m_165692_(1f)))).m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_BONE.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(1f, 2f))))));
    }

    protected LootTable.Builder createTaintedZombieRemainsTable(Block block) {
        return LootTable.m_79147_().m_79161_((LootPool.Builder)this.m_247733_(block, LootPool.m_79043_().m_165133_(ConstantValue.m_165692_(2f)).m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_FLESH.get()).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_(1f, 2f)))).m_79076_(LootItem.m_79579_((ItemLike)WitherStormModItems.WITHERED_BONE.get()).m_79078_(SetItemCountFunction.m_165412_(ConstantValue.m_165692_(1f))))));
    }
}
