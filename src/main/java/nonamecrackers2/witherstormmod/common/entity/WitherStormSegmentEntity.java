package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A severed segment: its own heads and beams, but it follows and copies its parent Storm. */
public class WitherStormSegmentEntity extends WitherStormEntity {
   private UUID parentId;
   private int index;
   private int orphanedTicks;
   @javax.annotation.Nullable
   private WitherStormEntity.PlayDead lastSyncedParentState;

   public WitherStormSegmentEntity(EntityType<? extends WitherStormSegmentEntity> type, Level level) {
      super(type, level);
   }

   public void setParent(WitherStormEntity parent, int index) {
      this.parentId = parent.getUUID();
      this.index = index;
      copyParent(parent);
   }

   @Override
   protected boolean isSegment() {
      return true;
   }

   @Override
   public boolean canFallOnBack() {
      return false;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return EntityDimensions.scalable(15.0F, 17.5F);
   }

   private void copyParent(WitherStormEntity parent) {
      if (getPhase() != parent.getPhase()) setPhase(parent.getPhase());
      syncConsumedEntitiesFromParent(parent.getConsumedEntities());
      // The original synchronizes state changes, not the timer every tick. A segment
      // can therefore finish falling and settle before its parent does.
      if (lastSyncedParentState == null || lastSyncedParentState != parent.getPlayDeadState()) {
         syncParentPlayDeadState(parent);
      }
   }

   void syncParentPlayDeadState(WitherStormEntity parent) {
      syncPlayDeadStateFrom(parent);
      lastSyncedParentState = parent.getPlayDeadState();
   }

   @Override
   protected void followParent() {
      if (!(level() instanceof ServerLevel server) || parentId == null) return;
      if (!(server.getEntity(parentId) instanceof WitherStormEntity parent)) {
         if (++orphanedTicks > 1200) discard();
         return;
      }
      orphanedTicks = 0;
      copyParent(parent);
      Vec3 wanted = new Vec3(parent.getDesiredSegmentX(getOriginalSegmentIndex()),
         parent.getDesiredSegmentY(getOriginalSegmentIndex()), parent.getDesiredSegmentZ(getOriginalSegmentIndex()));
      Vec3 parentOffset = parent.position().subtract(position());
      if (parentOffset.lengthSqr() > 40000.0) {
         setPos(wanted.x, wanted.y, wanted.z);
      } else if (!isDeadOrPlayingDead()) {
         Vec3 offset = wanted.subtract(position());
         setDeltaMovement(offset.length() > 1.0 ? offset.normalize().scale(Math.min(0.4, offset.length() * 0.02)) : Vec3.ZERO);
      }
      setYRot(parent.yBodyRot);
      setYBodyRot(parent.yBodyRot);
   }

   /** Original mirrored mapping: created index 0 follows desired slot 1; index 1 follows slot 2. */
   private int getOriginalSegmentIndex() {
      return index == 0 ? 1 : 2;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (parentId != null) tag.putUUID("Parent", parentId);
      tag.putInt("SegmentIndex", index);
      if (lastSyncedParentState != null) tag.putInt("ParentPlayDeadState", lastSyncedParentState.ordinal());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Parent")) parentId = tag.getUUID("Parent");
      index = tag.getInt("SegmentIndex");
      if (tag.contains("ParentPlayDeadState")) {
         int raw = tag.getInt("ParentPlayDeadState");
         if (raw >= 0 && raw < WitherStormEntity.PlayDead.values().length)
            lastSyncedParentState = WitherStormEntity.PlayDead.values()[raw];
      }
   }
}
