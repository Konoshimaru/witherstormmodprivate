package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.network.syncher.SynchedEntityData;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * A real multipart collision part for one of the Storm's heads.
 *
 * The original mod maintains a separate AABB for every head. NeoForge exposes multipart
 * parts to entity picking and collision queries, so these parts make those head bounds
 * independently hittable instead of pretending the entire Storm is one hitbox.
 */
public final class WitherStormHeadPart extends PartEntity<WitherStormEntity> {
   private final int headIndex;

   public WitherStormHeadPart(WitherStormEntity parent, int headIndex) {
      super(parent);
      if (headIndex < 0 || headIndex > 2) {
         throw new IllegalArgumentException("Invalid Wither Storm head index: " + headIndex);
      }
      this.headIndex = headIndex;
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public int getHeadIndex() {
      return this.headIndex;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      // The parent owns and synchronizes all head state.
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
      // The original head AABBs have a 0.5-block half-extent before phase 4 and
      // a 3-block half-extent from phase 4 onward.
      float diameter = this.getParent().getPhase() >= 4 ? 6.0F : 1.0F;
      return EntityDimensions.scalable(diameter, diameter);
   }

   @Override
   public boolean isPickable() {
      return this.getParent().isAlive() && !this.getParent().isDeadOrDying();
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return this.getParent().hurtHeadPart(this.headIndex, source, amount);
   }

   @Override
   public boolean is(Entity entity) {
      return entity == this || entity == this.getParent();
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }
}
