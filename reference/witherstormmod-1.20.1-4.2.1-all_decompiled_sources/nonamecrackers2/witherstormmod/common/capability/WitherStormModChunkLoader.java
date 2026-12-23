/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.capability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ibm.icu.impl.locale.XCldrStub;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.ChunkLoader;
import nonamecrackers2.witherstormmod.common.util.WitherStormModNBTUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WitherStormModChunkLoader {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final TicketType<ChunkPos> WITHER_STORM = TicketType.m_9462_("witherstormmod:wither_storm", Comparator.comparingLong(ChunkPos::m_45588_));
    public static final TicketType<ChunkPos> LOAD = TicketType.m_9465_("witherstormmod:load", Comparator.comparingLong(ChunkPos::m_45588_), 100);
    private final ServerLevel level;
    private final Map<UUID, WitherStormModChunkLoader.Instance> instances = (Map<UUID, WitherStormModChunkLoader.Instance>)(Map)Maps.newHashMap();
    private List<ChunkPos> lastKnownPositions = (List<ChunkPos>)(List)Lists.newArrayList();
    private boolean loadedLastKnown;

    public WitherStormModChunkLoader(ServerLevel level) {
        this.level = level;
    }

    public @Nullable WitherStormModChunkLoader.Instance getInstance(UUID id) {
        return (WitherStormModChunkLoader.Instance)this.instances.get(id);
    }

    public Map<UUID, WitherStormModChunkLoader.Instance> getInstances() {
        return (Map<UUID, WitherStormModChunkLoader.Instance>)(Map)XCldrStub.ImmutableMap.copyOf(this.instances);
    }

    public boolean hasChunkLoaders() {
        return !this.instances.isEmpty();
    }

    public void refreshAllLoaders() {
        Iterator var1 = this.instances.values().iterator();
        while (true) {
            if (!var1.hasNext()) break;
            WitherStormModChunkLoader.Instance instance = (WitherStormModChunkLoader.Instance)var1.next();
            instance.unload();
            instance.load();
            LOGGER.debug("Refreshed chunk loaders");
        }
    }

    public void tick() {
        if (this.hasChunkLoaders()) {
            this.level.m_8886_();
        }
        if (!this.loadedLastKnown) {
            int count = 0;
            Iterator var2 = this.lastKnownPositions.iterator();
            while (true) {
                if (!var2.hasNext()) break;
                ChunkPos pos = (ChunkPos)var2.next();
                count++;
                this.level.m_7726_().m_8387_(LOAD, pos, 2, pos);
            }
            LOGGER.debug("Loaded {} chunks for initial loading sequence in {}", Integer.valueOf(count), this.level.m_46472_());
            this.loadedLastKnown = true;
        }
        Iterator var1 = this.level.m_8583_().iterator();
        while (true) {
            if (!var1.hasNext()) break;
            Entity entity = (Entity)var1.next();
            if (!(entity instanceof ChunkLoader)) {
                continue;
            }
            ChunkLoader loader = (ChunkLoader)entity;
            if (!loader.shouldLoad()) {
                continue;
            }
            WitherStormModChunkLoader.Instance instance = (WitherStormModChunkLoader.Instance)this.instances.computeIfAbsent(entity.m_20148_(), this::lambda$tick$0 /* captured: entity, loader */);
            instance.updateCurrentPosition((ChunkPos)entity.m_146902_());
        }
        Iterator<Map.Entry<UUID, WitherStormModChunkLoader.Instance>> iterator = (Iterator<Map.Entry<UUID, WitherStormModChunkLoader.Instance>>)(Iterator)this.instances.entrySet().iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Map.Entry<UUID, WitherStormModChunkLoader.Instance> entry = (Map.Entry<UUID, WitherStormModChunkLoader.Instance>)(Map.Entry)(Map.Entry)iterator.next();
            WitherStormModChunkLoader.Instance instance = (WitherStormModChunkLoader.Instance)entry.getValue();
            if (instance.loader.isStillValidForChunkLoading()) {
                if (((Boolean)WitherStormModConfig.SERVER.shouldChunkLoadWhenNoPlayers.get()).booleanValue() || this.level.m_7654_().m_7416_() > 0) {
                    if (!instance.checkAndClearNeedsInit()) {
                        continue;
                    }
                    instance.load();
                    continue;
                }
                if (instance.needsInit) {
                    continue;
                }
                instance.unload();
                instance.needsInit = true;
                continue;
            }
            instance.unload();
            iterator.remove();
        }
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        if (!this.instances.isEmpty()) {
            tag.m_128365_("LastKnownPositions", WitherStormModNBTUtil.writeChunkPosList(this.instances.values().stream().map(WitherStormModChunkLoader.Instance::getPos).toList()));
        }
        return tag;
    }

    public void read(CompoundTag tag) {
        if (tag.m_128441_("LastKnownPositions")) {
            this.lastKnownPositions = (List<ChunkPos>)(List)WitherStormModNBTUtil.readChunkPosList(tag.m_128469_("LastKnownPositions"));
        }
    }
}
