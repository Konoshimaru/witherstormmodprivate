package nonamecrackers2.witherstormmod.common.entity.ai.witherstorm;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;

public final class PersistentTrackedEntities {
   private static final int TICKS_TILL_REMOVE_SAVED = 80;
   private final List<Entity> currentTrackedEntities = new ArrayList<>();
   private final List<UUID> savedTrackedEntities = new ArrayList<>();
   private int tickCount;
   private boolean hasLoadedSaved;

   public void tick(ServerLevel level) {
      tickCount++;
      Iterator<UUID> iterator = savedTrackedEntities.iterator();
      while (iterator.hasNext()) {
         UUID id = iterator.next();
         Entity entity = level.getEntity(id);
         if (entity != null && !entity.isRemoved()) {
            currentTrackedEntities.add(entity);
            iterator.remove();
         } else if (tickCount > TICKS_TILL_REMOVE_SAVED) {
            iterator.remove();
         }
      }
   }

   public List<Entity> getCurrentTrackedEntities() {
      return List.copyOf(currentTrackedEntities);
   }

   public void trackEntityToConsume(Entity entity) {
      currentTrackedEntities.add(entity);
   }

   public void stopTrackingEntity(Entity entity) {
      currentTrackedEntities.remove(entity);
   }

   public boolean contains(Entity entity) {
      return currentTrackedEntities.contains(entity);
   }

   public void clearAll() {
      currentTrackedEntities.clear();
   }

   public void clearAndMakeAllFall() {
      for (Entity tracked : currentTrackedEntities) {
         tracked.setNoGravity(false);
         if (tracked instanceof BlockClusterEntity cluster) {
            cluster.setPhysics(true);
         }
      }
      currentTrackedEntities.clear();
   }

   public void destroyAllClusters() {
      Iterator<Entity> iterator = currentTrackedEntities.iterator();
      while (iterator.hasNext()) {
         Entity tracked = iterator.next();
         if (tracked instanceof BlockClusterEntity) {
            iterator.remove();
            tracked.discard();
         }
      }
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      ListTag list = new ListTag();
      Set<UUID> ids = new LinkedHashSet<>(savedTrackedEntities);
      for (Entity entity : currentTrackedEntities) {
         ids.add(entity.getUUID());
      }
      for (UUID id : ids) {
         CompoundTag entry = new CompoundTag();
         entry.putUUID("UUID", id);
         list.add(entry);
      }
      tag.put("Entities", list);
      return tag;
   }

   public void read(CompoundTag tag) {
      if (hasLoadedSaved) {
         return;
      }
      savedTrackedEntities.clear();
      ListTag list = tag.getList("Entities", Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
         CompoundTag entry = list.getCompound(i);
         if (entry.hasUUID("UUID")) {
            UUID id = entry.getUUID("UUID");
            if (!savedTrackedEntities.contains(id)) {
               savedTrackedEntities.add(id);
            }
         }
      }
      hasLoadedSaved = true;
   }
}
