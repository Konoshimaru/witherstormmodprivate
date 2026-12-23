/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

public class ClusterBuilderHelper {
    private static final ResourceLocation BOWELS_LOOT;
    private static final SimpleWeightedRandomList<Block> OUTSIDE;
    private static final SimpleWeightedRandomList<Block> BLOCKS;
    private static final SimpleWeightedRandomList<Block> JUNK;
    private static final SimpleWeightedRandomList<Block> DECORATION;
    private static final SimpleWeightedRandomList<Block> CHEWED;
    static final /* synthetic */ boolean $assertionsDisabled;

    public static BlockClusterEntity buildSmallRandomDeathCluster(Level level, RandomSource random, int radius) {
        Map<BlockPos, BlockState> states = (Map<BlockPos, BlockState>)(Map)Maps.newLinkedHashMap();
        int i = 0;
        while (i <= 3) {
            BlockPos offset = new BlockPos(random.m_188503_(radius) - radius, random.m_188503_(radius) - radius, random.m_188503_(radius) - radius);
            int x = -radius;
            while (x < radius) {
                int y = -radius;
                while (y < radius) {
                    int z = -radius;
                    while (z < radius) {
                        int sqrt = Mth.m_14143_(Mth.m_14116_((float)(x * x) + 1f + ((float)(y * y) + 1f) + ((float)(z * z) + 1f)));
                        if (sqrt > radius) {
                            z++;
                            continue;
                        }
                        BlockPos pos = new BlockPos(x, y, z).m_121955_(offset);
                        if (states.containsKey(pos)) {
                            z++;
                            continue;
                        }
                        BlockState state;
                        if (random.m_188501_() < 0.975f) {
                            state = ((Block)JUNK.m_216820_(random).orElse(Blocks.f_50016_)).m_49966_();
                        } else {
                            state = ((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get()).m_49966_();
                        }
                        states.put(pos, state);
                        z++;
                    }
                    y++;
                }
                x++;
            }
            i++;
        }
        BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(level);
        if (!($assertionsDisabled) && (!(cluster != null))) {
            throw new AssertionError();
        }
        cluster.populate(states);
        Iterator var5 = states.entrySet().iterator();
        while (true) {
            if (!var5.hasNext()) break;
            Map.Entry<BlockPos, BlockState> entry = (Map.Entry<BlockPos, BlockState>)(Map.Entry)(Map.Entry)var5.next();
            BlockState state = (BlockState)entry.getValue();
            if (!state.m_60713_((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get())) {
                continue;
            }
            BlockPos pos = ((BlockPos)entry.getKey()).m_121955_(cluster.getStartPos());
            CompoundTag tileData = new CompoundTag();
            BlockEntity.m_187468_(tileData, (BlockEntityType)WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get());
            tileData.m_128405_("x", pos.m_123341_());
            tileData.m_128405_("y", pos.m_123342_());
            tileData.m_128405_("z", pos.m_123343_());
            tileData.m_128359_("LootTable", (String)BOWELS_LOOT.toString());
            cluster.addTileData(tileData);
        }
        return cluster;
    }

    public static BlockClusterEntity buildRandomDeathCluster(Level level, RandomSource random, int radius) {
        Map<BlockPos, BlockState> states = (Map<BlockPos, BlockState>)(Map)Maps.newLinkedHashMap();
        radius = radius + random.m_188503_(2);
        float stretch = 3f;
        int i = 0;
        while (i <= 3) {
            float xStretch = stretch * Math.max(0.5f, random.m_188501_());
            float yStretch = stretch;
            float zStretch = stretch * Math.max(0.5f, random.m_188501_());
            int offsetR = radius - 1;
            BlockPos offset = new BlockPos(random.m_188503_(offsetR * 2) - offsetR, random.m_188503_(radius * 2) - radius, random.m_188503_(radius * 2) - radius);
            int x = -radius;
            while (x < radius) {
                int y = -radius;
                while (y < radius) {
                    int z = -radius;
                    while (z < radius) {
                        int sqrt = Mth.m_14143_(Mth.m_14116_((float)(x * x) * xStretch + 1f + ((float)(y * y) * yStretch + 1f) + ((float)(z * z) * zStretch + 1f)));
                        if (sqrt > radius) {
                            z++;
                            continue;
                        }
                        SimpleWeightedRandomList<Block> list = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)OUTSIDE;
                        if (sqrt < radius - 1) {
                            list = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)BLOCKS;
                        }
                        int randomY = random.m_188503_(2);
                        int l = -randomY;
                        while (l <= randomY) {
                            BlockPos pos = new BlockPos(x, y - l, z).m_121955_(offset);
                            if (states.containsKey(pos)) {
                                l++;
                                continue;
                            }
                            BlockState state;
                            if (random.m_188501_() < 0.999f) {
                                state = ((Block)list.m_216820_(random).orElse(Blocks.f_50016_)).m_49966_();
                            } else {
                                state = ((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get()).m_49966_();
                            }
                            states.put(pos, state);
                            l++;
                        }
                        z++;
                    }
                    y++;
                }
                x++;
            }
            i++;
        }
        Map<BlockPos, BlockState> toAdd = (Map<BlockPos, BlockState>)(Map)Maps.newHashMap();
        Iterator var6 = states.entrySet().iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Map.Entry<BlockPos, BlockState> entry = (Map.Entry<BlockPos, BlockState>)(Map.Entry)(Map.Entry)var6.next();
            BlockPos above = ((BlockPos)entry.getKey()).m_7494_();
            if (states.containsKey(above)) {
                continue;
            }
            if (random.m_188503_(3) != 0) {
                continue;
            }
            BlockState decoration = ((Block)DECORATION.m_216820_(random).orElse(Blocks.f_50016_)).m_49966_();
            toAdd.put(above, decoration);
        }
        BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(level);
        Objects.requireNonNull(states);
        toAdd.forEach(states::put);
        cluster.populate(states);
        Iterator var7 = states.entrySet().iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Map.Entry<BlockPos, BlockState> entry = (Map.Entry<BlockPos, BlockState>)(Map.Entry)(Map.Entry)var7.next();
            BlockState state = (BlockState)entry.getValue();
            if (!state.m_60713_((Block)WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get())) {
                continue;
            }
            BlockPos pos = ((BlockPos)entry.getKey()).m_121955_(cluster.getStartPos());
            CompoundTag tileData = new CompoundTag();
            BlockEntity.m_187468_(tileData, (BlockEntityType)WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get());
            tileData.m_128405_("x", pos.m_123341_());
            tileData.m_128405_("y", pos.m_123342_());
            tileData.m_128405_("z", pos.m_123343_());
            tileData.m_128359_("LootTable", (String)BOWELS_LOOT.toString());
            cluster.addTileData(tileData);
        }
        return cluster;
    }

    public static BlockClusterEntity buildPhlegmClusterWithItems(Level level, RandomSource random, List<ItemStack> items, @Nullable Component name, int experience) {
        int size = items.size();
        List<ListTag> seperatedItemTags = (List<ListTag>)(List)Lists.newArrayList();
        int currentSlot = 0;
        ListTag currentListTag = new ListTag();
        int i = 0;
        while (i < size) {
            ItemStack stack = (ItemStack)items.get(i);
            if (stack.m_41619_()) {
                i++;
                continue;
            }
            if (currentSlot >= 25) {
                currentSlot = currentSlot - 25;
                seperatedItemTags.add(currentListTag);
                currentListTag = new ListTag();
            }
            CompoundTag tag = new CompoundTag();
            tag.m_128344_("Slot", (byte)currentSlot);
            stack.m_41777_().m_41739_(tag);
            currentListTag.add(tag);
            currentSlot = currentSlot + random.m_216332_(1, 3);
            i++;
        }
        seperatedItemTags.add(currentListTag);
        int experiencePerPhlegm = experience / seperatedItemTags.size();
        List<CompoundTag> tagsPerPhlegmBlock = seperatedItemTags.stream().filter(Predicate.not(ListTag::isEmpty)).map(ClusterBuilderHelper::lambda$buildPhlegmClusterWithItems$0 /* captured: experiencePerPhlegm */).toList();
        BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(level);
        List<BlockPos> availablePositions = (List<BlockPos>)(List)Lists.newArrayList();
        int radius = 1;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    availablePositions.add(new BlockPos(x, y, z));
                }
            }
        }
        Map<BlockPos, CompoundTag> phlegmBlocks = (Map<BlockPos, CompoundTag>)(Map)Maps.newHashMap();
        int i = 0;
        while (true) {
            if (i >= tagsPerPhlegmBlock.size()) break;
            if (i >= availablePositions.size()) {
                i++;
                continue;
            }
            int index = 0;
            if (availablePositions.size() > 0) {
                index = random.m_188503_(availablePositions.size());
            }
            BlockPos pos = (BlockPos)availablePositions.get(index);
            availablePositions.remove(index);
            CompoundTag tag = (CompoundTag)tagsPerPhlegmBlock.get(i);
            phlegmBlocks.put(pos, tag);
            i++;
        }
        Map<BlockPos, BlockState> blocks = (Map)phlegmBlocks.entrySet().stream().map(ClusterBuilderHelper::lambda$buildPhlegmClusterWithItems$1).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        Iterator var16 = availablePositions.iterator();
        while (true) {
            if (!var16.hasNext()) break;
            BlockPos leftOver = (BlockPos)var16.next();
            if (random.m_188501_() <= 0.6f) {
                continue;
            }
            blocks.put(leftOver, ((Block)CHEWED.m_216820_(random).get()).m_49966_());
        }
        cluster.populate(blocks);
        var16 = phlegmBlocks.entrySet().iterator();
        while (true) {
            if (!var16.hasNext()) break;
            Map.Entry<BlockPos, CompoundTag> entry = (Map.Entry<BlockPos, CompoundTag>)(Map.Entry)(Map.Entry)var16.next();
            CompoundTag tag = (CompoundTag)entry.getValue();
            BlockPos pos = ((BlockPos)entry.getKey()).m_121955_(cluster.getStartPos());
            BlockEntity.m_187468_(tag, (BlockEntityType)WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get());
            tag.m_128405_("x", pos.m_123341_());
            tag.m_128405_("y", pos.m_123342_());
            tag.m_128405_("z", pos.m_123343_());
            if (name != null) {
                tag.m_128359_("CustomName", (String)Component.Serializer.m_130703_(name));
            }
            cluster.addTileData(tag);
        }
        return cluster;
    }

    static {
        $assertionsDisabled = !ClusterBuilderHelper.class.desiredAssertionStatus();
        BOWELS_LOOT = new ResourceLocation("witherstormmod", "chests/bowels_general");
        OUTSIDE = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), 20).m_146271_((Block)WitherStormModBlocks.INFECTED_FLESH_BLOCK.get(), 3).m_146271_((Block)WitherStormModBlocks.TAINTED_PLANKS.get(), 1).m_146271_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE.get(), 1).m_146270_();
        BLOCKS = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), 20).m_146271_((Block)WitherStormModBlocks.TAINTED_SAND.get(), 15).m_146271_((Block)WitherStormModBlocks.TAINTED_DIRT.get(), 10).m_146271_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE.get(), 10).m_146271_((Block)WitherStormModBlocks.TAINTED_STONE.get(), 10).m_146271_((Block)WitherStormModBlocks.TAINTED_PLANKS.get(), 8).m_146271_((Block)WitherStormModBlocks.TAINTED_LOG.get(), 5).m_146271_((Block)WitherStormModBlocks.TAINTED_LEAVES.get(), 2).m_146271_((Block)WitherStormModBlocks.INFECTED_FLESH_BLOCK.get(), 5).m_146270_();
        JUNK = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), 8).m_146271_((Block)WitherStormModBlocks.TAINTED_SAND.get(), 5).m_146271_((Block)WitherStormModBlocks.TAINTED_SANDSTONE.get(), 3).m_146271_((Block)WitherStormModBlocks.TAINTED_DIRT.get(), 4).m_146271_((Block)WitherStormModBlocks.TAINTED_COBBLESTONE.get(), 6).m_146271_((Block)WitherStormModBlocks.TAINTED_STONE.get(), 6).m_146271_((Block)WitherStormModBlocks.TAINTED_DUST_BLOCK.get(), 2).m_146271_((Block)WitherStormModBlocks.TAINTED_GLASS.get(), 2).m_146271_((Block)WitherStormModBlocks.TAINTED_PUMPKIN.get(), 1).m_146271_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get(), 1).m_146271_((Block)WitherStormModBlocks.TAINTED_BONE_PILE.get(), 1).m_146271_((Block)WitherStormModBlocks.TAINTED_WOOD.get(), 4).m_146271_((Block)WitherStormModBlocks.TAINTED_PLANKS.get(), 6).m_146271_((Block)WitherStormModBlocks.TAINTED_LOG.get(), 6).m_146271_((Block)WitherStormModBlocks.TAINTED_LEAVES.get(), 4).m_146270_();
        DECORATION = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((Block)WitherStormModBlocks.TAINTED_DUST.get(), 10).m_146271_((Block)WitherStormModBlocks.TAINTED_MUSHROOM.get(), 5).m_146271_((Block)WitherStormModBlocks.TAINTED_BONE_PILE.get(), 1).m_146271_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_SITTING.get(), 1).m_146270_();
        CHEWED = (SimpleWeightedRandomList<Block>)(SimpleWeightedRandomList)SimpleWeightedRandomList.m_146263_().m_146271_((Block)WitherStormModBlocks.TAINTED_FLESH_BLOCK.get(), 10).m_146271_((Block)WitherStormModBlocks.INFECTED_FLESH_BLOCK.get(), 10).m_146271_((Block)WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get(), 2).m_146271_((Block)WitherStormModBlocks.TAINTED_BONE_PILE.get(), 2).m_146270_();
    }
}
