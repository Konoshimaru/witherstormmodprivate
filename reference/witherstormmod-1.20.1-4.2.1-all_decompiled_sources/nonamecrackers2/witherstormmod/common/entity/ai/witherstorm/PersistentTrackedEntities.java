/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public class PersistentTrackedEntities {
    private static final int TICKS_TILL_REMOVE_SAVED = 80;
    private List<Entity> currentTrackedEntities = (List<Entity>)(List)Lists.newArrayList();
    private List<UUID> savedTrackedEntities = (List<UUID>)(List)Lists.newArrayList();
    private int tickCount;
    private boolean hasLoadedSaved;

    public void tick(ServerLevel level) {
        this.tickCount = this.tickCount + 1;
        Iterator<UUID> iterator = (Iterator<UUID>)(Iterator)this.savedTrackedEntities.iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            UUID id = (UUID)iterator.next();
            Entity entity = level.m_8791_(id);
            if (entity != null && !entity.m_213877_()) {
                this.currentTrackedEntities.add(entity);
                iterator.remove();
            } else {
                if (this.tickCount <= 80) {
                    continue;
                }
                iterator.remove();
            }
        }
    }

    public List<Entity> getCurrentTrackedEntities() {
        return (List<Entity>)(List)ImmutableList.copyOf(this.currentTrackedEntities);
    }

    public void trackEntityToConsume(Entity entity) {
        this.currentTrackedEntities.add(entity);
    }

    public void stopTrackingEntity(Entity entity) {
        this.currentTrackedEntities.remove(entity);
    }

    public boolean contains(Entity entity) {
        return this.currentTrackedEntities.contains(entity);
    }

    public void clearAll() {
        this.currentTrackedEntities.clear();
    }

    public void clearAndMakeAllFall() {
        int size = this.currentTrackedEntities.size();
        int i = 0;
        while (i < size) {
            Entity tracked = (Entity)this.currentTrackedEntities.get(i);
            tracked.m_20242_(false);
            if (!(tracked instanceof BlockClusterEntity)) {
                i++;
                continue;
            }
            ((BlockClusterEntity)tracked).setPhysics(true);
            i++;
        }
        this.currentTrackedEntities.clear();
    }

    public void destroyAllClusters() {
        Iterator<Entity> iterator = (Iterator<Entity>)(Iterator)this.currentTrackedEntities.iterator();
        while (true) {
            if (!iterator.hasNext()) break;
            Entity tracked = (Entity)iterator.next();
            if (!(tracked instanceof BlockClusterEntity)) {
                continue;
            }
            iterator.remove();
            tracked.m_146870_();
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        List<UUID> toSave = (List<UUID>)(List)Lists.newArrayList(this.savedTrackedEntities);
        toSave.addAll(this.currentTrackedEntities.stream().map(Entity::m_20148_).toList());
        Iterator var4 = toSave.iterator();
        while (true) {
            if (!var4.hasNext()) break;
            UUID id = (UUID)var4.next();
            list.add(NbtUtils.m_129226_(id));
        }
        tag.m_128365_("Entities", list);
        return tag;
    }

    public void read(CompoundTag tag) {
        if (!this.hasLoadedSaved) {
            this.savedTrackedEntities.clear();
            ListTag list = tag.m_128437_("Entities", 11);
            int i = 0;
            while (true) {
                if (i >= list.size()) break;
                UUID id = NbtUtils.m_129233_(list.get(i));
                this.savedTrackedEntities.add(id);
                i++;
            }
            this.hasLoadedSaved = true;
        }
    }
}
