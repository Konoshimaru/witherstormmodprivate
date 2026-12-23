/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.common.capability.PlayerWitherStormData;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModPacketHandlers;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.packet.ShakeScreenMessage;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;
import nonamecrackers2.witherstormmod.common.util.EquipmentHelper;
import nonamecrackers2.witherstormmod.mixin.MixinFallingBlock;
import nonamecrackers2.witherstormmod.mixin.MixinPointedDripstoneBlock;

public class WorldUtil {
    public static <T extends Entity> List<T> getPerformantEntitiesOfClass(ServerLevel world, Class<T> clazz, AABB box, @Nullable Predicate<? super T> predicate) {
        return (List<T>)(List)world.m_6443_(clazz, box, (Predicate)predicate);
    }

    public static <T extends Entity> List<T> getPerformantEntitiesOfClass(ServerLevel world, Class<T> clazz, AABB box) {
        return (List<T>)(List)WorldUtil.getPerformantEntitiesOfClass(world, clazz, box, (Predicate<? super T>)(Predicate)EntitySelector.f_20408_);
    }

    public static List<BlockEntity> getBlockEntitiesInAABB(Level world, AABB box) {
        List<BlockEntity> blockEntities = new ArrayList();
        ChunkSource source = world.m_7726_();
        int minChunkX = Mth.m_14107_(box.f_82288_ / 16.0);
        int minChunkZ = Mth.m_14107_(box.f_82290_ / 16.0);
        int maxChunkX = Mth.m_14165_(box.f_82291_ / 16.0);
        int maxChunkZ = Mth.m_14165_(box.f_82293_ / 16.0);
        int x = minChunkX;
        while (x < maxChunkX) {
            int z = minChunkZ;
            while (z < maxChunkZ) {
                ChunkAccess chunk = source.m_62227_(x, z, false);
                if (chunk == null) {
                    z++;
                    continue;
                }
                for (BlockPos pos : chunk.m_5928_()) {
                    if (!box.m_82390_((Vec3)Vec3.m_82539_(pos))) {
                        continue;
                    }
                    blockEntities.add(chunk.m_7702_(pos));
                }
                z++;
            }
            x++;
        }
        return blockEntities;
    }

    public static <T> @Nullable T getNearest(List<T> objects, Vec3 center, Function<T, Vec3> toVec) {
        double distance = -1.0;
        T toReturn = null;
        Iterator var6 = objects.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            T t = (T)var6.next();
            Vec3 vec = (Vec3)toVec.apply(t);
            double d0 = vec.m_82557_(center);
            if (distance == -1.0 || d0 < distance) {
                distance = d0;
                toReturn = t;
            }
        }
        return toReturn;
    }

    public static List<WitherStormEntity> getAllStorms(ServerLevel level) {
        return (List)Lists.newArrayList(level.m_8583_()).stream().filter(WorldUtil::lambda$getAllStorms$0).collect(Collectors.mapping(WorldUtil::lambda$getAllStorms$1, Collectors.toList()));
    }

    public static boolean checkForIntersect(AABB box, Vec3 start, Vec3 end) {
        double d0 = 1.7976931348623157e308;
        boolean flag = false;
        Optional<Vec3> optional = (Optional<Vec3>)(Optional)box.m_82371_(start, end);
        if (optional.isPresent()) {
            double d1 = start.m_82557_((Vec3)optional.get());
            if (d1 < d0) {
                flag = true;
                d0 = d1;
            }
        }
        if (box.m_82390_(start)) {
            flag = true;
        }
        return flag;
    }

    public static boolean areaLoaded(Level level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                ChunkPos chunkPos = new ChunkPos(center);
                ChunkAccess chunk = level.m_6522_(chunkPos.f_45578_ + x, chunkPos.f_45579_ + z, ChunkStatus.f_62326_, false);
                if (!(chunk instanceof LevelChunk)) {
                    return false;
                }
                FullChunkStatus type = ((LevelChunk)chunk).m_287138_();
                if (type.m_287205_(FullChunkStatus.BLOCK_TICKING)) continue;
                return false;
            }
        }
        return true;
    }

    public static boolean isLoaded(ServerLevel level, BlockPos pos) {
        ChunkAccess chunk = level.m_6522_(SectionPos.m_123171_(pos.m_123341_()), SectionPos.m_123171_(pos.m_123343_()), ChunkStatus.f_62326_, false);
        if (!(chunk instanceof LevelChunk)) {
            return false;
        }
        FullChunkStatus type = ((LevelChunk)chunk).m_287138_();
        if (!type.m_287205_(FullChunkStatus.ENTITY_TICKING)) {
            return false;
        }
        return level.m_7726_().f_8325_.m_143145_().m_183913_(ChunkPos.m_151388_(pos));
    }

    public static boolean isInAnOpenArea(Entity entity) {
        int radius = 5;
        Integer lowest = null;
        for (int x = -radius; x < radius; x++) {
            for (int z = -radius; z < radius; z++) {
                int height = entity.m_9236_().m_6924_(Heightmap.Types.WORLD_SURFACE, entity.m_146903_() + x, entity.m_146907_() + z);
                if (!(lowest == null || lowest.intValue() > height)) continue;
                lowest = height;
            }
        }
        return entity.m_20186_() >= (double)lowest.intValue() - 10.0;
    }

    public static boolean hasLineOfSight(Entity caster, Entity target) {
        return WorldUtil.raycast(caster, target, 300.0).m_6662_() == HitResult.Type.MISS;
    }

    public static boolean canSeeOrIsNotInASmallArea(Entity entity, Entity target) {
        PlayerWitherStormData data = (PlayerWitherStormData)target.getCapability(WitherStormModCapabilities.PLAYER_WITHER_STORM_DATA).orElse(null);
        if (data != null) {
            return (data.isInAnOpenArea()) || (!(!WorldUtil.hasLineOfSight(entity, target)));
        }
        return (WorldUtil.isInAnOpenArea(target)) || (!(!WorldUtil.hasLineOfSight(entity, target)));
    }

    public static List<BlockState> getBlockStatesBetweenClosed(Level level, BlockPos min, BlockPos max) {
        List<BlockState> states = (List<BlockState>)(List)Lists.newArrayList();
        Iterator var4 = BlockPos.m_121940_(min, max).iterator();
        while (true) {
            if (!var4.hasNext()) break;
            BlockPos pos = (BlockPos)var4.next();
            states.add(level.m_8055_(pos));
        }
        return states;
    }

    public static int getHeightStartingAt(Level level, int height, int x, int z) {
        BlockPos pos = new BlockPos(x, height, z);
        LevelChunk chunk = level.m_46745_(pos);
        while (true) {
            if (pos.m_123342_() <= level.m_141937_()) break;
            if (!chunk.m_8055_(pos).m_60795_()) break;
            pos = pos.m_7495_();
        }
        return pos.m_123342_();
    }

    public static int getCeilingStartingAt(Level level, int height, int x, int z) {
        BlockPos pos = new BlockPos(x, height, z);
        while (true) {
            if (pos.m_123342_() >= level.m_151558_()) break;
            if (!level.m_8055_(pos).m_60795_()) break;
            pos = pos.m_7494_();
        }
        return pos.m_123342_();
    }

    public static BlockHitResult raycast(Entity caster, Entity entity, double maxDist) {
        Vec3 pos = caster.m_146892_();
        Vec3 entityPos = entity.m_146892_();
        Vec3 delta = entityPos.m_82546_(pos);
        double dist = Math.sqrt(delta.f_82479_ * delta.f_82479_ + delta.f_82480_ * delta.f_82480_ + delta.f_82481_ * delta.f_82481_);
        delta = delta.m_82490_(dist > maxDist ? maxDist / dist : 1.0);
        Vec3 end = pos.m_82549_(delta);
        return caster.m_9236_().m_45547_(new ClipContext(pos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
    }

    public static @Nullable BlockPos forEachBlockSpiralOutwards(Level level, BlockPos starting, int radius, Predicate<BlockPos> consumer) {
        if (consumer.test(starting)) {
            return starting;
        }
        for (int i = 0; i <= radius; i++) {
            for (int x = -i; x <= i; x++) {
                for (int z = -i; z <= i; z++) {
                    BlockPos first = new BlockPos(x, i, z).m_121955_(starting);
                    BlockPos second = new BlockPos(x, -i, z).m_121955_(starting);
                    if (consumer.test(first)) {
                        return first;
                    }
                    if (!(consumer.test(second))) continue;
                    return second;
                }
            }
            for (int y = -(i - 1); y <= i - 1; y++) {
                for (int x = -i; x <= i; x++) {
                    BlockPos first = new BlockPos(x, y, i).m_121955_(starting);
                    BlockPos second = new BlockPos(x, y, -i).m_121955_(starting);
                    if (consumer.test(first)) {
                        return first;
                    }
                    if (!(consumer.test(second))) continue;
                    return second;
                }
            }
            for (int y = -(i - 1); y <= i - 1; y++) {
                for (int z = -(i - 1); z <= i - 1; z++) {
                    BlockPos first = new BlockPos(i, y, z).m_121955_(starting);
                    BlockPos second = new BlockPos(-i, -y, z).m_121955_(starting);
                    if (consumer.test(first)) {
                        return first;
                    }
                    if (!(consumer.test(second))) continue;
                    return second;
                }
            }
        }
        return null;
    }

    public static @Nullable Pair<BlockPos, StructureStart> findNearestMapStructure(ServerLevel level, TagKey<Structure> tag, BlockPos pos, int radius, boolean addReference) {
        if (!level.m_7654_().m_129910_().m_246337_().m_247749_()) {
            return null;
        }
        Optional<HolderSet.Named<Structure>> optional = (Optional<HolderSet.Named<Structure>>)(Optional)level.m_9598_().m_175515_(Registries.f_256944_).m_203431_(tag);
        if (optional.isEmpty()) {
            return null;
        }
        return (Pair<BlockPos, StructureStart>)(Pair)WorldUtil.findNearestMapStructure(level, (HolderSet<Structure>)(HolderSet)(HolderSet)(HolderSet)optional.get(), pos, radius, addReference);
    }

    private static @Nullable Pair<BlockPos, StructureStart> findNearestMapStructure(ServerLevel level, HolderSet<Structure> set, BlockPos pos, int radius, boolean addReference) {
        ChunkGeneratorStructureState chunkgeneratorstructurestate = level.m_7726_().m_255415_();
        Map<StructurePlacement, Set<Holder<Structure>>> map = new Object2ObjectArrayMap();
        Iterator var7 = set.iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Holder<Structure> holder = (Holder<Structure>)(Holder)(Holder)var7.next();
            for (StructurePlacement structureplacement : chunkgeneratorstructurestate.m_255260_(holder)) {
                ((Set)map.computeIfAbsent(structureplacement, WorldUtil::lambda$findNearestMapStructure$2)).add(holder);
            }
        }
        if (map.isEmpty()) {
            return null;
        }
        Pair<BlockPos, StructureStart> pair2 = null;
        double d2 = 1.7976931348623157e308;
        StructureManager structuremanager = level.m_215010_();
        List<Map.Entry<StructurePlacement, Set<Holder<Structure>>>> list = new ArrayList(map.size());
        Iterator var12 = map.entrySet().iterator();
        while (true) {
            if (!var12.hasNext()) break;
            Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry = (Map.Entry<StructurePlacement, Set<Holder<Structure>>>)(Map.Entry)(Map.Entry)var12.next();
            StructurePlacement structureplacement1 = (StructurePlacement)entry.getKey();
            if (structureplacement1 instanceof ConcentricRingsStructurePlacement) {
                ConcentricRingsStructurePlacement concentricringsstructureplacement = (ConcentricRingsStructurePlacement)structureplacement1;
                Pair<BlockPos, StructureStart> pair = (Pair<BlockPos, StructureStart>)(Pair)WorldUtil.getNearestGeneratedConcentricRingStructure((Set<Holder<Structure>>)(Set)(Set)entry.getValue(), level, structuremanager, pos, addReference, concentricringsstructureplacement);
                if (pair != null) {
                    BlockPos blockpos = (BlockPos)pair.getFirst();
                    double d0 = pos.m_123331_(blockpos);
                    if (d0 < d2) {
                        d2 = d0;
                        pair2 = pair;
                    }
                }
                continue;
            }
            if (!(structureplacement1 instanceof RandomSpreadStructurePlacement)) {
                continue;
            }
            list.add(entry);
        }
        if (!list.isEmpty()) {
            int i = SectionPos.m_123171_(pos.m_123341_());
            int j = SectionPos.m_123171_(pos.m_123343_());
            int k = 0;
            while (k <= radius) {
                boolean flag = false;
                Iterator var16 = list.iterator();
                while (true) {
                    if (!var16.hasNext()) break;
                    Map.Entry<StructurePlacement, Set<Holder<Structure>>> entry1 = (Map.Entry<StructurePlacement, Set<Holder<Structure>>>)(Map.Entry)(Map.Entry)var16.next();
                    RandomSpreadStructurePlacement randomspreadstructureplacement = (RandomSpreadStructurePlacement)entry1.getKey();
                    Pair<BlockPos, StructureStart> pair1 = (Pair<BlockPos, StructureStart>)(Pair)WorldUtil.getNearestGeneratedRandomPlacementStructure((Set<Holder<Structure>>)(Set)(Set)entry1.getValue(), (LevelReader)level, structuremanager, i, j, k, addReference, chunkgeneratorstructurestate.m_254887_(), randomspreadstructureplacement);
                    if (pair1 == null) {
                        continue;
                    }
                    flag = true;
                    double d1 = pos.m_123331_((Vec3i)pair1.getFirst());
                    if (d1 >= d2) {
                        continue;
                    }
                    d2 = d1;
                    pair2 = pair1;
                }
                if (flag) {
                    return pair2;
                }
                k++;
            }
        }
        return pair2;
    }

    private static @Nullable Pair<BlockPos, StructureStart> getNearestGeneratedConcentricRingStructure(Set<Holder<Structure>> set, ServerLevel level, StructureManager manager, BlockPos pos, boolean addReference, ConcentricRingsStructurePlacement placement) {
        List<ChunkPos> list = (List<ChunkPos>)(List)level.m_7726_().m_255415_().m_255182_(placement);
        if (list == null) {
            throw new IllegalStateException("Somehow tried to find structures for a placement that doesn't exist");
        }
        Pair<BlockPos, StructureStart> pair = null;
        double d0 = 1.7976931348623157e308;
        BlockPos.MutableBlockPos blockpos_mutableblockpos = new BlockPos.MutableBlockPos();
        Iterator var11 = list.iterator();
        while (true) {
            if (!var11.hasNext()) break;
            ChunkPos chunkpos = (ChunkPos)var11.next();
            blockpos_mutableblockpos.m_122178_(SectionPos.m_175554_(chunkpos.f_45578_, 8), 32, SectionPos.m_175554_(chunkpos.f_45579_, 8));
            double d1 = blockpos_mutableblockpos.m_123331_(pos);
            boolean flag = (pair == null) || (!(d1 >= d0));
            if (!flag) {
                continue;
            }
            Pair<BlockPos, StructureStart> pair1 = (Pair<BlockPos, StructureStart>)(Pair)WorldUtil.getStructureGeneratingAt(set, (LevelReader)level, manager, addReference, (StructurePlacement)placement, chunkpos);
            if (pair1 == null) {
                continue;
            }
            pair = pair1;
            d0 = d1;
        }
        return pair;
    }

    private static @Nullable Pair<BlockPos, StructureStart> getNearestGeneratedRandomPlacementStructure(Set<Holder<Structure>> set, LevelReader level, StructureManager manager, int xSectionCoord, int zSectionCoord, int radius, boolean addReference, long seed, RandomSpreadStructurePlacement placement) {
        int i = placement.m_205003_();
        int j = -radius;
        while (j <= radius) {
            boolean flag = (j == -radius) || (!(j != radius));
            int k = -radius;
            while (k <= radius) {
                boolean flag1 = (k == -radius) || (!(k != radius));
                if (flag || flag1) {
                    int l = xSectionCoord + i * j;
                    int i1 = zSectionCoord + i * k;
                    ChunkPos chunkpos = placement.m_227008_(seed, l, i1);
                    Pair<BlockPos, StructureStart> pair = (Pair<BlockPos, StructureStart>)(Pair)WorldUtil.getStructureGeneratingAt(set, level, manager, addReference, (StructurePlacement)placement, chunkpos);
                    if (pair == null) {
                        k++;
                        continue;
                    }
                    return pair;
                }
                k++;
            }
            j++;
        }
        return null;
    }

    private static @Nullable Pair<BlockPos, StructureStart> getStructureGeneratingAt(Set<Holder<Structure>> set, LevelReader level, StructureManager manager, boolean addReference, StructurePlacement placement, ChunkPos pos) {
        Iterator var6 = set.iterator();
        while (true) {
            if (!var6.hasNext()) break;
            Holder<Structure> holder = (Holder<Structure>)(Holder)(Holder)var6.next();
            StructureCheckResult structurecheckresult = manager.m_220473_(pos, (Structure)holder.m_203334_(), addReference);
            if (structurecheckresult == StructureCheckResult.START_NOT_PRESENT) {
                continue;
            }
            ChunkAccess chunkaccess = level.m_46819_(pos.f_45578_, pos.f_45579_, ChunkStatus.f_62315_);
            StructureStart structurestart = manager.m_220512_(SectionPos.m_175562_(chunkaccess), (Structure)holder.m_203334_(), chunkaccess);
            if (structurestart == null) {
                continue;
            }
            if (!structurestart.m_73603_()) {
                continue;
            }
            if (!((!addReference) || (!(!WorldUtil.tryAddReference(manager, structurestart))))) continue;
            return (Pair<BlockPos, StructureStart>)(Pair)Pair.of(placement.m_227039_(structurestart.m_163625_()), structurestart);
        }
        return null;
    }

    private static boolean tryAddReference(StructureManager manager, StructureStart start) {
        if (start.m_73606_()) {
            manager.m_220484_(start);
            return true;
        }
        return false;
    }

    public static boolean isBlockExposed(Level level, BlockPos pos) {
        BlockState posState = level.m_8055_(pos);
        if (posState.m_61138_(BlockStateProperties.f_61362_)) {
            return true;
        }
        if ((level.m_46859_(pos)) || (!(!level.m_46801_(pos)))) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.m_121945_(direction);
            if (!((level.m_46859_(neighborPos)) || (!(!level.m_46801_(neighborPos))))) continue;
            return true;
        }
        return false;
    }

    public static void doCaveRumble(ServerLevel level, ServerPlayer player, double rumbleIntensity, RandomSource random) {
        int ceiling = WorldUtil.getCeilingStartingAt(level, player.m_146904_(), player.m_146903_(), player.m_146907_());
        int chance = (int)(10.0 * (1.0 - Math.sqrt(rumbleIntensity)));
        int caveVinesBerryDropChance = (int)(4.0 * (1.0 - Math.sqrt(rumbleIntensity)));
        int caveInChance = (int)(12.0 * (1.0 - Math.sqrt(rumbleIntensity)));
        int dripStoneLengthChance = (int)(6.0 * (1.0 - Math.sqrt(rumbleIntensity)));
        WitherStormModPacketHandlers.MAIN.send(PacketDistributor.PLAYER.with(WorldUtil::lambda$doCaveRumble$3 /* captured: player */), new ShakeScreenMessage(180f, (float)(12.0 * Math.sqrt(((Double)WitherStormModConfig.SERVER.caveRumbleIntensity.get()).doubleValue()))));
        player.m_6330_((SoundEvent)WitherStormModSoundEvents.EARTH_RUMBLE.get(), SoundSource.AMBIENT, 1f, 1f);
        if (ceiling < level.m_151558_()) {
            int radius = 64;
            int x = -radius;
            while (x < radius) {
                int z = -radius;
                while (z < radius) {
                    if (chance < 1 || random.m_188503_(chance) == 0) {
                        int finalX = player.m_146903_() + x;
                        int finalZ = player.m_146907_() + z;
                        int y = WorldUtil.getCeilingStartingAt(level, player.m_146904_() + 4, finalX, finalZ);
                        BlockPos pos = new BlockPos(finalX, y, finalZ);
                        BlockState state = level.m_8055_(pos);
                        boolean flag = true;
                        int i = 0;
                        while (i < 20) {
                            BlockState current = level.m_8055_(pos);
                            if (current.m_60713_(Blocks.f_152588_)) {
                                if (dripStoneLengthChance >= 1) {
                                    if (random.m_188503_(dripStoneLengthChance) == 0) {
                                        if (!MixinPointedDripstoneBlock.callIsStalagmite(current)) {
                                            MixinPointedDripstoneBlock.callSpawnFallingStalactite(current, level, pos);
                                        }
                                        flag = true;
                                        break;
                                    }
                                }
                                if (!MixinPointedDripstoneBlock.callIsStalagmite(current)) {
                                    MixinPointedDripstoneBlock.callSpawnFallingStalactite(current, level, pos);
                                }
                                flag = true;
                                break;
                            }
                            if (current.m_60734_() instanceof CaveVines) {
                                if (caveVinesBerryDropChance < 1 || random.m_188503_(caveVinesBerryDropChance) == 0) {
                                    if (!CaveVines.m_152951_(current)) {
                                        pos = pos.m_7494_();
                                        i++;
                                        continue;
                                    }
                                    CaveVines.m_269473_(null, current, level, pos);
                                    flag = true;
                                }
                            }
                            pos = pos.m_7494_();
                            i++;
                        }
                        if (!flag) {
                            z++;
                            continue;
                        }
                        pos = pos.m_175288_(y);
                        BlockState below = level.m_8055_(pos.m_7495_());
                        boolean canDropBlock = !(!FallingBlock.m_53241_(below)) && (!(pos.m_123342_() < level.m_141937_()));
                        Block var22 = state.m_60734_();
                        if (var22 instanceof FallingBlock) {
                            FallingBlock block = (FallingBlock)var22;
                            if (!state.m_60713_(Blocks.f_152588_)) {
                                if (canDropBlock) {
                                    FallingBlockEntity entity = FallingBlockEntity.m_201971_(level, pos, state);
                                    ((MixinFallingBlock)block).callFalling(entity);
                                }
                            }
                        }
                        if (!state.m_204336_(WitherStormModBlockTags.CAVE_IN_BLACKLIST)) {
                            if (canDropBlock) {
                                if (caveInChance < 1 || random.m_188503_(caveInChance) == 0) {
                                    double randomMomentum = 0.25 * random.m_188500_();
                                    int rotationDelta = random.m_188503_(257) - 128;
                                    BlockClusterEntity cluster = (BlockClusterEntity)((EntityType)WitherStormModEntityTypes.BLOCK_CLUSTER.get()).m_20615_(level);
                                    cluster.populateWithRadius(pos, 1f, WorldUtil::lambda$doCaveRumble$4);
                                    cluster.setTime(50);
                                    cluster.setShouldCrumble(false);
                                    cluster.setRotationDelta(new Vec2((float)rotationDelta * 0.0625f, (float)rotationDelta * 0.0625f));
                                    cluster.m_20242_(false);
                                    cluster.m_20334_(0.0, randomMomentum, 0.0);
                                    cluster.setPhysics(true);
                                    level.m_7967_(cluster);
                                }
                            }
                        }
                        if (!WorldUtil.isBlockExposed(level, pos)) {
                            z++;
                            continue;
                        }
                        level.m_8767_(new BlockParticleOption(ParticleTypes.f_123814_, state), (double)finalX + 0.5, (double)y, (double)finalZ + 0.5, 2, 0.5, 0.5, 0.5, 0.0);
                        level.m_8767_(new BlockParticleOption(ParticleTypes.f_123794_, state), (double)finalX + 0.5, (double)y, (double)finalZ + 0.5, 4, 0.5, 0.5, 0.5, 1.0);
                    }
                    z++;
                }
                x++;
            }
        }
        int radius = 16;
        int x = -radius;
        while (x < radius) {
            int y = -radius;
            while (y < radius) {
                int z = -radius;
                while (z < radius) {
                    if (chance < 1 || random.m_188503_(chance) == 0) {
                        int finalX = player.m_146903_() + x;
                        int finalY = player.m_146904_() + y;
                        int finalZ = player.m_146907_() + z;
                        BlockPos pos = new BlockPos(finalX, finalY, finalZ);
                        BlockState state = level.m_8055_(pos);
                        Block block = state.m_60734_();
                        if (block instanceof RedstoneLampBlock) {
                            if (!((Boolean)WitherStormModConfig.SERVER.caveRumblesMessWithRedstone.get()).booleanValue()) {
                                z++;
                                continue;
                            }
                            if (((Boolean)state.m_61143_(RedstoneLampBlock.f_55654_)).booleanValue()) {
                                z++;
                                continue;
                            }
                            level.m_6933_(pos, (BlockState)state.m_61124_(RedstoneLampBlock.f_55654_, Boolean.TRUE), 2, 0);
                            level.m_186460_(pos, block, 20 + random.m_188503_(10));
                            z++;
                            continue;
                        }
                        if (block instanceof TrapDoorBlock) {
                            boolean isOpen = ((Boolean)state.m_61143_(TrapDoorBlock.f_57514_)).booleanValue();
                            boolean isBottom = state.m_61143_(TrapDoorBlock.f_57515_) == Half.BOTTOM;
                            if (isOpen && isBottom) {
                                level.m_46597_(pos, (BlockState)state.m_61124_(TrapDoorBlock.f_57514_, Boolean.FALSE));
                            }
                            if (!isOpen && !isBottom) {
                                level.m_46597_(pos, (BlockState)state.m_61124_(TrapDoorBlock.f_57514_, Boolean.TRUE));
                            }
                            z++;
                            continue;
                        }
                        if (block instanceof RedStoneOreBlock) {
                            int randomized = random.m_188503_(70);
                            level.m_7731_(pos, (BlockState)state.m_61124_(RedStoneOreBlock.f_55450_, Boolean.TRUE), 2);
                            level.m_186460_(pos, block, 10 + randomized);
                            z++;
                            continue;
                        }
                        if (block instanceof LeverBlock) {
                            if (!((Boolean)WitherStormModConfig.SERVER.caveRumblesMessWithRedstone.get()).booleanValue()) {
                                z++;
                                continue;
                            }
                            level.m_46597_(pos, (BlockState)state.m_61122_(LeverBlock.f_54622_));
                            z++;
                            continue;
                        }
                        if (block instanceof ButtonBlock) {
                            ButtonBlock buttonBlock = (ButtonBlock)block;
                            if (!((Boolean)WitherStormModConfig.SERVER.caveRumblesMessWithRedstone.get()).booleanValue()) {
                                z++;
                                continue;
                            }
                            buttonBlock.m_51116_(state, level, pos);
                            z++;
                            continue;
                        }
                        if (block instanceof PressurePlateBlock) {
                            if (!((Boolean)WitherStormModConfig.SERVER.caveRumblesMessWithRedstone.get()).booleanValue()) {
                                z++;
                                continue;
                            }
                            int randomized = random.m_188503_(60);
                            level.m_7731_(pos, (BlockState)state.m_61124_(PressurePlateBlock.f_55249_, Boolean.TRUE), 2);
                            level.m_186460_(pos, block, randomized);
                            z++;
                            continue;
                        }
                        if (block instanceof SculkSensorBlock) {
                            SculkSensorBlock sculkSensor = (SculkSensorBlock)block;
                            sculkSensor.m_141947_(level, pos, state, player);
                            z++;
                            continue;
                        }
                        if (block instanceof NoteBlock) {
                            if (!((Boolean)WitherStormModConfig.SERVER.caveRumblesMessWithRedstone.get()).booleanValue()) {
                                z++;
                                continue;
                            }
                            level.m_46597_(pos, (BlockState)state.m_61122_(NoteBlock.f_55013_));
                            z++;
                            continue;
                        }
                        if (!(block instanceof BellBlock)) {
                            z++;
                            continue;
                        }
                        BellBlock bellBlock = (BellBlock)block;
                        bellBlock.m_49712_(level, pos, null);
                    }
                    z++;
                }
                y++;
            }
            x++;
        }
    }

    public static List<Integer> getStormIds(WitherStormEntity entity) {
        return (List)((List<WitherStormEntity>)(List)WorldUtil.getAllStorms((ServerLevel)entity.m_9236_())).stream().collect(Collectors.mapping(Entity::m_19879_, Collectors.toList()));
    }

    public static @Nullable Mob summonRandomMob(ServerLevel world, BlockPos start, RandomSource random, int diameter, SimpleWeightedRandomList<EntityType<? extends Mob>> types, boolean advancedMobs) {
        EntityType<? extends Mob> type = (EntityType<? extends Mob>)(EntityType)(EntityType)types.m_216820_(random).get();
        BlockPos pos = WorldUtil.getRandomNearbyPos((Level)world, start, random, (EntityType<?>)(EntityType)type, diameter, 5);
        if (pos != null) {
            if (WorldUtil.hasEnoughSpace(world, (EntityDimensions)type.m_20680_(), pos)) {
                Mob entity = (Mob)type.m_20615_(world);
                DifficultyInstance difficulty = world.m_6436_(entity.m_20183_());
                ForgeEventFactory.onFinalizeSpawn(entity, world, difficulty, MobSpawnType.TRIGGERED, null, null);
                if (WitherSickened.CAN_WEAR_ARMOR.test(entity) && entity instanceof Monster) {
                    Monster monster = (Monster)entity;
                    EquipmentHelper.applyEquipment(monster, difficulty, advancedMobs);
                }
                entity.m_6034_((double)pos.m_123341_() + 0.5, (double)(pos.m_123342_() + 1), (double)pos.m_123343_() + 0.5);
                entity.m_8032_();
                entity.m_21373_();
                entity.m_21530_();
                world.m_8767_((SimpleParticleType)WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, random.m_188583_(), random.m_188583_(), random.m_188583_(), 0.2);
                world.m_8767_(ParticleTypes.f_123755_, entity.m_20185_(), entity.m_20188_(), entity.m_20189_(), 20, random.m_188583_(), random.m_188583_(), random.m_188583_(), 0.01);
                world.m_47205_(entity);
                return entity;
            }
        }
        return null;
    }

    public static @Nullable BlockPos getRandomNearbyPos(Level level, BlockPos start, RandomSource random, EntityType<?> type, int diameter, int attempts) {
        for (int i = 0; i < attempts; i++) {
            int x = start.m_123341_() + random.m_188503_(diameter) - diameter / 2;
            int z = start.m_123343_() + random.m_188503_(diameter) - diameter / 2;
            int y = level.m_5452_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).m_123342_();
            BlockPos pos = new BlockPos(x, y, z);
            if (!(!(!NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, level, pos, (EntityType)type)) && (!(pos.m_123331_(start) <= 6.0)))) continue;
            return pos;
        }
        return null;
    }

    private static boolean hasEnoughSpace(Level level, EntityDimensions dimensions, BlockPos spawnPos) {
        Iterator var3 = BlockPos.m_121940_(spawnPos, spawnPos.m_121955_(BlockPos.m_274561_((double)dimensions.f_20377_, (double)dimensions.f_20378_, (double)dimensions.f_20377_))).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockPos pos = (BlockPos)var3.next();
            if (level.m_8055_(pos).m_60812_(level, pos).m_83281_()) {
                continue;
            }
            return false;
        }
        return true;
    }
}
