/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.util;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

public class EvolutionProfiler {
    private final Int2ObjectMap<Integer> ticksToEvolve = new Int2ObjectOpenHashMap();
    private final List<Integer> consumedEntitiesPerSeconds = (List<Integer>)(List)Lists.newArrayList();
    private double consumedEntitiesPerSecond;
    private int ticksSinceLastPhase;
    private int lastConsumedEntities;
    private boolean isProfiling;

    public void tick(WitherStormEntity storm) {
        this.ticksSinceLastPhase = this.ticksSinceLastPhase + 1;
        MinecraftServer server = storm.m_9236_().m_7654_();
        if (this.ticksToEvolve.containsKey(7)) {
            ObjectIterator var3 = this.ticksToEvolve.int2ObjectEntrySet().iterator();
            while (true) {
                if (!var3.hasNext()) break;
                Int2ObjectMap.Entry<Integer> entry = (Int2ObjectMap.Entry<Integer>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var3.next();
                int phase = entry.getIntKey();
                int ticks = ((Integer)entry.getValue()).intValue();
                Component message = Component.m_237113_(ticks + " ticks to evolve from " + phase - 1 + " to " + phase).m_130940_(ChatFormatting.GOLD);
                for (ServerPlayer player : server.m_6846_().m_11314_()) {
                    player.m_213846_(message);
                }
            }
            this.isProfiling = false;
        }
        if (this.ticksSinceLastPhase % 20 == 0) {
            this.consumedEntitiesPerSeconds.add(Integer.valueOf(storm.getConsumedEntities() - this.lastConsumedEntities));
            this.lastConsumedEntities = storm.getConsumedEntities();
            int size = this.consumedEntitiesPerSeconds.size();
            int sum = 0;
            Iterator var5 = this.consumedEntitiesPerSeconds.iterator();
            while (true) {
                if (!var5.hasNext()) break;
                int i = ((Integer)var5.next()).intValue();
                sum = sum + i;
            }
            this.consumedEntitiesPerSecond = (double)sum / (double)size;
            if (this.consumedEntitiesPerSeconds.size() > 60) {
                this.consumedEntitiesPerSeconds.clear();
                var5 = server.m_6846_().m_11314_().iterator();
                while (true) {
                    if (!var5.hasNext()) break;
                    ServerPlayer player = (ServerPlayer)var5.next();
                    player.m_213846_((Component)Component.m_237113_("Consumed entities per second for phase " + storm.getPhase() + ": " + this.consumedEntitiesPerSecond).m_130940_(ChatFormatting.YELLOW));
                }
            }
        }
    }

    public void onEvolve(WitherStormEntity storm) {
        int phase = storm.getPhase();
        this.ticksToEvolve.put(phase, Integer.valueOf(this.ticksSinceLastPhase));
        Component message = Component.m_237113_("Phase " + phase - 1 + " to " + phase + " took " + this.ticksSinceLastPhase + " ticks").m_130940_(ChatFormatting.GOLD);
        Iterator var4 = storm.m_9236_().m_7654_().m_6846_().m_11314_().iterator();
        while (true) {
            if (!var4.hasNext()) break;
            ServerPlayer player = (ServerPlayer)var4.next();
            player.m_213846_(message);
        }
        this.ticksSinceLastPhase = 0;
    }

    public void begin() {
        this.isProfiling = true;
        this.ticksToEvolve.clear();
        this.ticksSinceLastPhase = 0;
        this.consumedEntitiesPerSeconds.clear();
        this.consumedEntitiesPerSecond = 0.0;
    }

    public boolean isProfiling() {
        return this.isProfiling;
    }

    public double getConsumedEntitiesPerSecond() {
        return this.consumedEntitiesPerSecond;
    }

    public void save(CompoundTag tag) {
        tag.m_128379_("IsProfiling", this.isProfiling);
        tag.m_128405_("TicksSinceLastPhase", this.ticksSinceLastPhase);
        ListTag list = new ListTag();
        ObjectIterator var3 = this.ticksToEvolve.int2ObjectEntrySet().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Int2ObjectMap.Entry<Integer> entry = (Int2ObjectMap.Entry<Integer>)(Int2ObjectMap.Entry)(Int2ObjectMap.Entry)var3.next();
            CompoundTag entryTag = new CompoundTag();
            entryTag.m_128405_("Phase", entry.getIntKey());
            entryTag.m_128405_("Ticks", ((Integer)entry.getValue()).intValue());
            list.add(entryTag);
        }
        tag.m_128365_("TicksToEvolve", list);
    }

    public void read(CompoundTag tag) {
        this.isProfiling = tag.m_128471_("IsProfiling");
        this.ticksSinceLastPhase = tag.m_128451_("TicksSinceLastPhase");
        ListTag list = tag.m_128437_("TicksToEvolve", 10);
        this.ticksToEvolve.clear();
        int i = 0;
        while (true) {
            if (i >= list.size()) break;
            CompoundTag entryTag = list.m_128728_(i);
            this.ticksToEvolve.put(entryTag.m_128451_("Phase"), Integer.valueOf(entryTag.m_128451_("Ticks")));
            i++;
        }
    }
}
