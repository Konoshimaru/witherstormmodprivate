package nonamecrackers2.witherstormmod.common.entity.part;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.network.syncher.SynchedEntityData;
import net.neoforged.neoforge.entity.PartEntity;
import nonamecrackers2.witherstormmod.common.entity.TentacleEntity;

/** Independently pickable and damageable section of a multipart command tentacle. */
public final class TentaclePartEntity extends PartEntity<TentacleEntity> {
   private final int segment;
   private final EntityDimensions dimensions;

   public TentaclePartEntity(TentacleEntity parent, int segment, float width, float height) {
      super(parent);
      this.segment = segment;
      this.dimensions = EntityDimensions.scalable(width, height);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public int getSegment() {
      return segment;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      // State and animation are owned by the parent tentacle.
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      // Multipart parts are not saved independently.
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      // Multipart parts are not saved independently.
   }

   @Override
   public EntityDimensions getDimensions(Pose pose) {
      return dimensions;
   }

   @Override
   public boolean isPickable() {
      return getParent().isAlive();
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return getParent().hurt(this, source, amount);
   }

   @Override
   public boolean is(Entity entity) {
      return entity == this || entity == getParent();
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }
}
