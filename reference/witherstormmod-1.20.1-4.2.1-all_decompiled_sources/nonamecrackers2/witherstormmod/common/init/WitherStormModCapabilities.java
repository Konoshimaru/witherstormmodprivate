/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.capability.ChunkLoadingBlockEntities;
import nonamecrackers2.witherstormmod.common.capability.EntityCapability;
import nonamecrackers2.witherstormmod.common.capability.PlayerWitherStormData;
import nonamecrackers2.witherstormmod.common.capability.WitherSicknessTracker;
import nonamecrackers2.witherstormmod.common.capability.WitherStormAutoSpawner;
import nonamecrackers2.witherstormmod.common.capability.WitherStormBowelsManager;
import nonamecrackers2.witherstormmod.common.capability.WitherStormModChunkLoader;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.WitherSickened;

public class WitherStormModCapabilities {
    public static final Capability<WitherStormModChunkLoader> CHUNK_LOADER = (Capability<WitherStormModChunkLoader>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.1());
    public static final Capability<WitherSicknessTracker> WITHER_SICKNESS_TRACKER = (Capability<WitherSicknessTracker>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.2());
    public static final Capability<PlayerWitherStormData> PLAYER_WITHER_STORM_DATA = (Capability<PlayerWitherStormData>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.3());
    public static final Capability<WitherStormBowelsManager> BOWELS_MANAGER = (Capability<WitherStormBowelsManager>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.4());
    public static final Capability<ChunkLoadingBlockEntities> CHUNK_LOADING_BLOCK_ENTITIES = (Capability<ChunkLoadingBlockEntities>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.5());
    public static final Capability<WitherStormAutoSpawner> WITHER_STORM_AUTO_SPAWNER = (Capability<WitherStormAutoSpawner>)(Capability)CapabilityManager.get(new WitherStormModCapabilities.6());

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(WitherSicknessTracker.class);
        event.register(PlayerWitherStormData.class);
        event.register(WitherStormBowelsManager.class);
        event.register(ChunkLoadingBlockEntities.class);
        event.register(WitherStormModChunkLoader.class);
        event.register(WitherStormAutoSpawner.class);
    }

    public static void attachWorldCapabilities(AttachCapabilitiesEvent<Level> event) {
        Level world = (Level)event.getObject();
        if (!world.f_46443_) {
            LazyOptional<ChunkLoadingBlockEntities> chunkLoadingBlockEntities = LazyOptional.of(WitherStormModCapabilities::lambda$attachWorldCapabilities$0 /* captured: world */);
            event.addCapability(new ResourceLocation("witherstormmod", "chunk_loading_block_entities"), new WitherStormModCapabilities.7(chunkLoadingBlockEntities));
            Objects.requireNonNull(chunkLoadingBlockEntities);
            event.addListener(chunkLoadingBlockEntities::invalidate);
            LazyOptional<WitherStormModChunkLoader> chunkLoader = LazyOptional.of(WitherStormModCapabilities::lambda$attachWorldCapabilities$1 /* captured: world */);
            event.addCapability(new ResourceLocation("witherstormmod", "chunk_loader"), new WitherStormModCapabilities.8(chunkLoader));
            Objects.requireNonNull(chunkLoader);
            event.addListener(chunkLoader::invalidate);
            if (world.m_46472_().m_135782_().equals(WitherStormMod.bowelsLocation())) {
                LazyOptional<WitherStormBowelsManager> bowelsManager = LazyOptional.of(WitherStormModCapabilities::lambda$attachWorldCapabilities$2 /* captured: world */);
                event.addCapability(new ResourceLocation("witherstormmod", "bowels_manager"), new WitherStormModCapabilities.9(bowelsManager));
                Objects.requireNonNull(bowelsManager);
                event.addListener(bowelsManager::invalidate);
            } else {
                if (world.m_46472_().equals(Level.f_46428_)) {
                    LazyOptional<WitherStormAutoSpawner> autoSpawner = LazyOptional.of(WitherStormModCapabilities::lambda$attachWorldCapabilities$3 /* captured: world */);
                    event.addCapability(new ResourceLocation("witherstormmod", "auto_spawner"), new WitherStormModCapabilities.10(autoSpawner));
                    Objects.requireNonNull(autoSpawner);
                    event.addListener(autoSpawner::invalidate);
                }
            }
        }
    }

    public static void attachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = (Entity)event.getObject();
        if (!(entity instanceof WitherSickened) && entity instanceof LivingEntity && ((Boolean)WitherStormModConfig.SERVER.witherSicknessEnabled.get()).booleanValue()) {
            LivingEntity living = (LivingEntity)entity;
            LazyOptional<WitherSicknessTracker> tracker = LazyOptional.of(WitherStormModCapabilities::lambda$attachEntityCapabilities$4 /* captured: living */);
            event.addCapability(new ResourceLocation("witherstormmod", "wither_sickness_tracker"), new EntityCapability.Serializable(WITHER_SICKNESS_TRACKER, tracker));
        }
        if (entity instanceof Player) {
            Player player = (Player)entity;
            LazyOptional<PlayerWitherStormData> data = LazyOptional.of(WitherStormModCapabilities::lambda$attachEntityCapabilities$5 /* captured: player */);
            event.addCapability(new ResourceLocation("witherstormmod", "wither_storm_data"), new EntityCapability.Serializable(PLAYER_WITHER_STORM_DATA, data));
        }
    }
}
