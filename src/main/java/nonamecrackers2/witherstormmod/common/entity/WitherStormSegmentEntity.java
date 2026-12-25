package nonamecrackers2.witherstormmod.common.entity;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A severed segment: its own heads and beams, but it follows and copies its parent Storm. */
public class WitherStormSegmentEntity extends WitherStormEntity {
   private UUID parentId;
   private int index;
   private int orphanedTicks;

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

   private void copyParent(WitherStormEntity parent) {
      if (getPhase() != parent.getPhase()) setPhase(parent.getPhase());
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
      Vec3 wanted = new Vec3(parent.getDesiredSegmentX(index + 1), parent.getDesiredSegmentY(index + 1) - getBbHeight() * 0.5,
         parent.getDesiredSegmentZ(index + 1));
      Vec3 offset = wanted.subtract(position());
      if (offset.horizontalDistance() > 200.0) {
         setPos(wanted.x, wanted.y, wanted.z);
         return;
      }
      setDeltaMovement(offset.length() > 1.0 ? offset.normalize().scale(Math.min(0.4, offset.length() * 0.02)) : Vec3.ZERO);
      setYRot(parent.getYRot());
      setYBodyRot(parent.getYRot());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (parentId != null) tag.putUUID("Parent", parentId);
      tag.putInt("SegmentIndex", index);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Parent")) parentId = tag.getUUID("Parent");
      index = tag.getInt("SegmentIndex");
   }
}
