/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModCapabilities;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModFeatures;
import nonamecrackers2.witherstormmod.common.init.WitherStormModStructures;
import nonamecrackers2.witherstormmod.common.util.BowelsTeleporter;
import nonamecrackers2.witherstormmod.common.util.WorldUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WitherStormBowelsManager {
    private static final Logger LOGGER = LogManager.getLogger("witherstormmod/WitherStormBowelsManager");
    private static final int ENTRANCE_SEARCH_RADIUS = 96;
    private static final int ENTRANCE_SEARCH_RADIUS_MIN = 35;
    private static BlockPos NORTH_HEAD_POS = new BlockPos(-2, 128, 27);
    private static BlockPos SOUTH_HEAD_POS = new BlockPos(-3, 128, -23);
    private final Map<UUID, Entity> queuedEnter = new HashMap();
    private final Map<Entity, Runnable> queuedLeave = new HashMap();
    private final List<BowelsInstance> instances = new ArrayList();
    private final ServerLevel world;
    private final Random random = new Random();
    @Nullable
    private Pair<BlockPos, StructureStart> nextAvailableStructure;

    public WitherStormBowelsManager(ServerLevel world) {
        this.world = world;
    }

    public WitherStormBowelsManager() {
        this.world = null;
    }

    public void read(CompoundTag compound) {
        ListTag list = compound.m_128437_("Instances", 10);
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag instanceCompound = list.m_128728_(i);
            this.instances.add(BowelsInstance.read(instanceCompound));
            i++;
        }
    }

    public CompoundTag write() {
        CompoundTag compound = new CompoundTag();
        ListTag list = new ListTag();
        Iterator var3 = this.instances.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var3.next();
            list.add(instance.write());
        }
        compound.m_128365_("Instances", list);
        return compound;
    }

    public @Nullable BowelsInstance getOrCreateInstanceFor(WitherStormEntity storm) {
        BowelsInstance instance = this.get(storm.m_20148_());
        if (instance == null) {
            LOGGER.debug("Searching for available bowels arena for entity {}", storm);
            Pair<BlockPos, StructureStart> start;
            if (this.nextAvailableStructure != null) {
                LOGGER.debug("Using pre-located structure...");
                start = (Pair<BlockPos, StructureStart>)(Pair)this.nextAvailableStructure;
                this.nextAvailableStructure = null;
            } else {
                start = (Pair<BlockPos, StructureStart>)(Pair)this.getAvailableStructure();
            }
            if (start != null) {
                instance = new BowelsInstance(start, storm.m_20148_());
            } else {
                LOGGER.error("Could not find an available bowels structure for {}. This shouldn't happen!", storm);
            }
        }
        return instance;
    }

    public @Nullable Pair<BlockPos, StructureStart> getAvailableStructure() {
        if (!this.world.m_7654_().m_129910_().m_246337_().m_247749_()) {
            this.world.m_7654_().m_6846_().m_11314_().forEach(WitherStormBowelsManager::lambda$getAvailableStructure$0);
            LOGGER.warn("Structures are disabled, meaning the bowels cannot be accessed. Please enable structures to have access to the final boss battle.");
            return null;
        }
        Holder<Structure> holder = (Holder<Structure>)(Holder)WitherStormBowelsManager.getBowels(this.world);
        StructureManager manager = this.world.m_215010_();
        BlockPos startPos = BlockPos.f_121853_;
        if (!this.instances.isEmpty()) {
            startPos = ((BowelsInstance)this.instances.get(this.instances.size() - 1)).getPos();
        }
        RandomSpreadStructurePlacement placement = null;
        Iterator var5 = this.world.m_7726_().m_255415_().m_255260_(holder).iterator();
        while (true) {
            if (!var5.hasNext()) break;
            StructurePlacement structurePlacement = (StructurePlacement)var5.next();
            if (structurePlacement instanceof RandomSpreadStructurePlacement) {
                RandomSpreadStructurePlacement p = (RandomSpreadStructurePlacement)structurePlacement;
                placement = p;
                break;
            }
        }
        if (placement == null) {
            LOGGER.error("The Bowels structure must be the random spread placement type!");
            return null;
        }
        int sectionX = SectionPos.m_123171_(startPos.m_123341_());
        int sectionZ = SectionPos.m_123171_(startPos.m_123343_());
        int area = 0;
        while (area <= 100) {
            int i = placement.m_205003_();
            int x = -area;
            while (x <= area) {
                boolean xFlag = (x == -area) || (!(x != area));
                int z = -area;
                while (z <= area) {
                    boolean zFlag = (z == -area) || (!(z != area));
                    if (xFlag || zFlag) {
                        int finalX = sectionX + i * x;
                        int finalZ = sectionZ + i * z;
                        ChunkPos potential = placement.m_227008_(this.world.m_7328_(), finalX, finalZ);
                        StructureCheckResult result = manager.m_220473_(potential, (Structure)holder.m_203334_(), false);
                        if (result == StructureCheckResult.START_NOT_PRESENT) {
                            z++;
                            continue;
                        }
                        ChunkAccess chunk = this.world.m_46819_(potential.f_45578_, potential.f_45579_, ChunkStatus.f_62315_);
                        StructureStart start = manager.m_220512_(SectionPos.m_175562_(chunk), (Structure)holder.m_203334_(), chunk);
                        if (start == null) {
                            z++;
                            continue;
                        }
                        if (!start.m_73603_()) {
                            z++;
                            continue;
                        }
                        BlockPos locatePos = placement.m_227039_(start.m_163625_());
                        if (!((List)this.instances.stream().filter(WitherStormBowelsManager::lambda$getAvailableStructure$1 /* captured: locatePos */).collect(Collectors.toList())).isEmpty()) {
                            z++;
                            continue;
                        }
                        return (Pair<BlockPos, StructureStart>)(Pair)Pair.of(locatePos, start);
                    }
                    z++;
                }
                x++;
            }
            area++;
        }
        return null;
    }

    public @Nullable BowelsInstance get(UUID uuid) {
        Iterator var2 = this.instances.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var2.next();
            if (!instance.witherStorm.equals(uuid)) {
                continue;
            }
            if (instance.isCompleted()) {
                continue;
            }
            return instance;
        }
        return null;
    }

    public void add(BowelsInstance instance) {
        if (!this.instances.contains(instance)) {
            this.instances.add(instance);
        }
    }

    public void onLoad() {
        Iterator var1 = this.instances.iterator();
        while (true) {
            if (!var1.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var1.next();
            instance.setup(this.world);
        }
        this.nextAvailableStructure = (Pair<BlockPos, StructureStart>)(Pair)this.getAvailableStructure();
        LOGGER.debug("Pre-locating a bowels arena: {}", this.nextAvailableStructure);
    }

    private @Nullable WitherStormEntity findStorm(UUID uuid) {
        MinecraftServer server = this.world.m_7654_();
        Iterator var3 = server.m_129785_().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Level world = (Level)var3.next();
            ServerLevel serverWorld = (ServerLevel)world;
            Entity entity = serverWorld.m_8791_(uuid);
            if (entity == null) {
                continue;
            }
            if (!(entity instanceof WitherStormEntity)) {
                continue;
            }
            return (WitherStormEntity)entity;
        }
        return null;
    }

    public BlockPos calculateEntrancePos(BowelsInstance instance) {
        BlockPos pos = instance.getPos();
        if (instance.getStart() != null) {
            boolean flag = true;
            if (((Boolean)WitherStormModConfig.SERVER.randomBowelsEntrace.get()).booleanValue()) {
                int startRadius = 96;
                while (startRadius > 35) {
                    int randomStartAngle = this.random.nextInt(360);
                    int angleOffset = 20;
                    int i = 0;
                    while (i < 360 / angleOffset) {
                        float angle = (float)randomStartAngle + (float)(angleOffset * i);
                        int x = (int)(Mth.m_14031_(angle * 0.017453292f) * (float)startRadius) + pos.m_123341_();
                        int z = (int)(Mth.m_14089_(angle * 0.017453292f) * (float)startRadius) + pos.m_123343_();
                        BlockPos currentPos = new BlockPos(x, 112, z);
                        for (int j = 0; j < 30; j++) {
                            if (!this.world.m_8055_(currentPos.m_7495_()).m_60713_(Blocks.f_50016_)) break;
                            currentPos = currentPos.m_7495_();
                        }
                        if (!NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, this.world, currentPos, EntityType.f_20532_)) {
                            i++;
                            continue;
                        }
                        int scanRadius = 10;
                        int totalAir = 0;
                        for (BlockState state : WorldUtil.getBlockStatesBetweenClosed(this.world, currentPos.m_7918_(-scanRadius, -scanRadius, -scanRadius), currentPos.m_7918_(scanRadius, scanRadius, scanRadius))) {
                            if (!state.m_60795_()) {
                                continue;
                            }
                            totalAir++;
                        }
                        float bias = (float)totalAir / 8000f;
                        if (bias > 0.2f) {
                            i++;
                            continue;
                        }
                        pos = currentPos;
                        flag = false;
                    }
                    startRadius += -10;
                }
            }
            if (flag) {
                Rotation rotation = ((StructurePiece)instance.getStart().m_73602_().get(0)).m_6830_();
                BlockPos offset = BlockPos.f_121853_.m_5487_(Direction.Axis.X, -112).m_7954_(rotation);
                pos = pos.m_6630_(120);
                pos = pos.m_121955_(offset);
                BlockState state = this.world.m_8055_(pos);
                while (true) {
                    if (!state.m_60713_(Blocks.f_50016_)) break;
                    if (pos.m_123342_() <= 0) break;
                    BlockPos below = pos.m_7495_();
                    state = this.world.m_8055_(below);
                    pos = below;
                }
                pos = pos.m_7494_();
            }
        } else {
            LOGGER.error("Structure start is null: {}", instance);
        }
        return pos;
    }

    public void setCompleted(WitherStormEntity entity, boolean completed) {
        BowelsInstance instance = this.get(entity.m_20148_());
        if (instance != null) {
            instance.setCompleted(completed);
        }
    }

    private void clean() {
        LOGGER.debug("Cleaning instances...");
        int successfullyCleaned = 0;
        Iterator var2 = this.instances.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var2.next();
            WitherStormEntity storm = this.findStorm(instance.witherStorm);
            if (instance.isCompleted()) {
                continue;
            }
            instance.setCompleted((storm == null) || (!(storm.m_6084_())));
            if (!instance.isCompleted()) {
                continue;
            }
            if (instance.getStart() != null) {
                instance.forceChunks(this.world, (BlockPos)instance.getCenter(), false);
                successfullyCleaned++;
                continue;
            }
            LOGGER.error("Bowels instance start is null! Cannot properly clean instance: {}", instance);
        }
        LOGGER.debug("Finished cleaning; successfully cleaned {} instances", Integer.valueOf(successfullyCleaned));
    }

    public @Nullable BowelsInstance getInstanceFromEntity(Entity entity) {
        double distance = -1.0;
        BowelsInstance finalInstance = null;
        Iterator var5 = this.instances.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var5.next();
            double d0 = entity.m_20183_().m_123331_((Vec3i)instance.getPos());
            if (distance == -1.0 || d0 < distance) {
                distance = d0;
                finalInstance = instance;
            }
        }
        return finalInstance;
    }

    public void prepareArena(BowelsInstance instance, WitherStormEntity storm) {
        if (instance.getStart() != null) {
            Rotation rotation = ((StructurePiece)instance.getStart().m_73602_().get(0)).m_6830_();
            BlockPos pos = instance.getCenter().m_6630_(110);
            BlockPos offset = BlockPos.f_121853_.m_5487_(Direction.Axis.X, -3).m_7954_(rotation);
            pos = pos.m_121955_(offset);
            if (!instance.hasPreparedArena()) {
                ((ConfiguredFeature)WitherStormModFeatures.getConfiguredFeature(this.world, WitherStormModFeatures.BOWELS_PODIUM_FEATURE.getId()).m_203334_()).m_224953_(this.world, (ChunkGenerator)this.world.m_7726_().m_8481_(), (RandomSource)RandomSource.m_216327_(), pos);
                int amount = 6 + this.random.nextInt(6);
                for (int i = 0; i < amount; i++) {
                    this.trySpawnTentacle(50, pos);
                }
                this.spawnHeads(rotation, (BlockPos)instance.getCenter());
                instance.setPreparedArena();
                LOGGER.debug("Prepared bowels arena for entity {}", storm);
            }
            if (instance.commandBlock == null) {
                CommandBlockEntity entity = this.createCommandBlock(pos, rotation, storm);
                instance.commandBlock = entity.m_20148_();
                this.world.m_7967_(entity);
            }
        } else {
            LOGGER.error("Structure start is null: {}", instance);
        }
    }

    private void trySpawnTentacle(int diameter, Vec3i center) {
        BlockPos pos = null;
        for (int i = 0; i < 10; i++) {
            int x = center.m_123341_() + this.random.nextInt(diameter) - diameter / 2;
            int z = center.m_123343_() + this.random.nextInt(diameter) - diameter / 2;
            int y = center.m_123342_();
            BlockPos currentPos = new BlockPos(x, y, z);
            for (int j = 0; j < 10; j++) {
                if (!this.world.m_8055_(currentPos.m_7495_()).m_60713_(Blocks.f_50016_)) break;
                currentPos = currentPos.m_7495_();
            }
            List<TentacleEntity> nearbyTentacles = (List<TentacleEntity>)(List)this.world.m_45976_(TentacleEntity.class, new AABB(currentPos).m_82400_(10.0));
            if (NaturalSpawner.m_47051_(SpawnPlacements.Type.ON_GROUND, this.world, currentPos, (EntityType)WitherStormModEntityTypes.TENTACLE.get()) && nearbyTentacles.isEmpty() && Math.sqrt(currentPos.m_123331_(center)) > 10.0) {
                pos = currentPos;
                break;
            }
        }
        if (pos != null) {
            TentacleEntity tentacle = (TentacleEntity)((EntityType)WitherStormModEntityTypes.TENTACLE.get()).m_262451_(this.world, null, null, pos, MobSpawnType.EVENT, false, false);
            if (tentacle != null) {
                if (this.hasEnoughSpace(tentacle, pos)) {
                    tentacle.setDormant(true);
                    tentacle.lerpCurlTo(0.1f, 0.05f * (float)tentacle.m_217043_().m_188583_(), 8);
                    this.world.m_47205_(tentacle);
                }
            }
        }
    }

    private boolean hasEnoughSpace(Entity entity, BlockPos spawnPos) {
        Iterator var3 = BlockPos.m_121940_(spawnPos, spawnPos.m_7918_(1, 8, 1)).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            BlockPos pos = (BlockPos)var3.next();
            if (this.world.m_8055_(pos).m_60812_(this.world, pos).m_83281_()) {
                continue;
            }
            return false;
        }
        return true;
    }

    private void spawnHeads(Rotation rotation, BlockPos structurePos) {
        BlockPos[] tmp0 = new BlockPos[2];
        tmp0[0] = NORTH_HEAD_POS;
        tmp0[1] = SOUTH_HEAD_POS;
        BlockPos[] offsets = tmp0;
        for (int i = 0; i < 2; i++) {
            BlockPos offset = offsets[i];
            offset = offset.m_7954_(rotation);
            BlockPos pos = structurePos.m_121955_(offset);
            WitherStormHeadEntity head = (WitherStormHeadEntity)((EntityType)WitherStormModEntityTypes.WITHER_STORM_HEAD.get()).m_262451_(this.world, null, null, pos, MobSpawnType.EVENT, false, false);
            float rot = WitherStormBowelsManager.rotate(rotation) + (i == 0 ? 180f : 0f);
            head.m_146922_(rot);
            head.m_146926_(60f);
            head.m_5618_(head.m_146908_());
            head.m_5616_(head.m_146908_());
            head.setActive(false);
            this.world.m_7967_(head);
        }
    }

    private CommandBlockEntity createCommandBlock(BlockPos pos, Rotation rotation, WitherStormEntity storm) {
        CommandBlockEntity entity = (CommandBlockEntity)((EntityType)WitherStormModEntityTypes.COMMAND_BLOCK.get()).m_20615_(this.world);
        entity.m_6034_((double)pos.m_123341_() + 0.5, (double)pos.m_123342_(), (double)pos.m_123343_() + 0.5);
        entity.setState(CommandBlockEntity.State.BOSSFIGHT);
        entity.setMode(CommandBlockEntity.Mode.TENTACLES);
        entity.setOwner(storm);
        entity.setOwnerUUID((UUID)storm.m_20148_());
        entity.m_146922_(WitherStormBowelsManager.rotate(rotation) + 90f);
        entity.m_5618_(entity.m_146908_());
        entity.m_5616_(entity.m_146908_());
        return entity;
    }

    private static float rotate(Rotation rotation) {
        switch (WitherStormBowelsManager.1.$SwitchMap$net$minecraft$world$level$block$Rotation[rotation.ordinal()]) {
            case 1:
                return 180f;
            case 2:
                return 270f;
            case 3:
                return 90f;
            default:
                return 0f;
        }
    }

    private void resetEmptyTimeIfNeeded() {
        Iterator var1 = this.instances.iterator();
        while (true) {
            if (!var1.hasNext()) break;
            BowelsInstance instance = (BowelsInstance)var1.next();
            if (!instance.isCompleted()) {
                this.world.m_8886_();
                break;
            }
        }
    }

    public static BowelsEnterStatus enter(ServerLevel world, WitherStormEntity storm, Entity entity) {
        BowelsEnterStatus flag = BowelsEnterStatus.ENTITY_CANNOT_CHANGE;
        if (entity.isAddedToWorld()) {
            if (entity.m_6072_()) {
                if (!entity.m_20159_()) {
                    if (!entity.m_20160_()) {
                        ServerLevel bowels = WitherStormMod.bowels(world);
                        WitherStormBowelsManager manager = (WitherStormBowelsManager)bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).orElse(null);
                        if (manager != null) {
                            if (storm.m_6084_()) {
                                BowelsInstance instance = manager.getOrCreateInstanceFor(storm);
                                if (instance != null) {
                                    manager.add(instance);
                                    instance.setup(bowels);
                                    manager.prepareArena(instance, storm);
                                    BlockPos pos = manager.calculateEntrancePos(instance);
                                    entity.changeDimension(bowels, new BowelsTeleporter(pos));
                                    LOGGER.info("{} is entering the bowels of {}", entity, storm);
                                    flag = BowelsEnterStatus.SUCCESS;
                                } else {
                                    flag = BowelsEnterStatus.CANT_SETUP_BOWELS;
                                    LOGGER.error("Failed to setup bowels! It's likely the mod could not locate an available bowels arena or failed to do so.");
                                }
                            }
                            manager.clean();
                        }
                    }
                }
            }
        }
        return flag;
    }

    public static void leave(ServerLevel world, Entity entity, @Nullable BowelsInstance instance) {
        if (entity.isAddedToWorld() && entity.m_6072_() && !entity.m_20159_() && !entity.m_20160_()) {
            world.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(WitherStormBowelsManager::lambda$leave$3 /* captured: instance, entity, world */);
        }
    }

    public static void queueEnter(ServerPlayer player, WitherStormEntity storm) {
        if (!player.m_9236_().m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation()) && player.m_6072_() && !player.m_20159_() && !player.m_20160_()) {
            ServerLevel bowels = WitherStormMod.bowels(player.m_284548_());
            bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(WitherStormBowelsManager::lambda$queueEnter$4 /* captured: storm, player */);
        }
    }

    public static void queueLeave(Entity entity) {
        WitherStormBowelsManager.queueLeave(entity, WitherStormBowelsManager::lambda$queueLeave$5);
    }

    public static void queueLeave(Entity entity, Runnable action) {
        if (entity.m_9236_().m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation()) && entity.m_6072_() && !entity.m_20159_() && !entity.m_20160_()) {
            ServerLevel bowels = WitherStormMod.bowels((ServerLevel)entity.m_9236_());
            bowels.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(WitherStormBowelsManager::lambda$queueLeave$6 /* captured: entity, action */);
        }
    }

    public static Holder<Structure> getBowels(ServerLevel level) {
        return (Holder<Structure>)(Holder)level.m_9598_().m_175515_(Registries.f_256944_).m_246971_(ResourceKey.m_135785_(Registries.f_256944_, WitherStormModStructures.BOWELS.getId()));
    }

    private static @Nullable StructureStart getAvailableStartAt(ServerLevel world, BlockPos pos) {
        ChunkAccess chunk = world.m_46819_(pos.m_123341_() >> 4, pos.m_123343_() >> 4, ChunkStatus.f_62315_);
        StructureStart start = world.m_215010_().m_220512_(SectionPos.m_175562_(chunk), (Structure)((Holder<Structure>)(Holder)WitherStormBowelsManager.getBowels(world)).m_203334_(), chunk);
        if (!(start == null) && (!(!start.m_73603_()))) {
            return start;
        }
        return null;
    }

    @SubscribeEvent
    public static void onDimensionLoad(LevelEvent.Load event) {
        Level level = (Level)event.getLevel();
        if (!level.m_5776_() && level.m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
            level.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(WitherStormBowelsManager::lambda$onDimensionLoad$7);
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        Level var2 = event.level;
        if (var2 instanceof ServerLevel) {
            ServerLevel world = (ServerLevel)var2;
            if (event.phase == TickEvent.Phase.START) {
                if (world.m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
                    world.getCapability(WitherStormModCapabilities.BOWELS_MANAGER).ifPresent(WitherStormBowelsManager::lambda$onWorldTick$10 /* captured: world */);
                    var2 = world.m_8583_().iterator();
                    while (true) {
                        if (!var2.hasNext()) break;
                        Entity entity = (Entity)var2.next();
                        if (entity == null) {
                            continue;
                        }
                        if (entity.m_20186_() >= 50.0) {
                            continue;
                        }
                        WitherStormBowelsManager.queueLeave(entity);
                    }
                }
            }
        }
    }
}
