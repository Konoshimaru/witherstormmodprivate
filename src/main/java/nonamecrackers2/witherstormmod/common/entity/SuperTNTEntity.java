package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;

/** Primed Super TNT. The vanilla explode() is private, so tick() is reimplemented here. */
public class SuperTNTEntity extends PrimedTnt {
   private static final EntityDataAccessor<Integer> START_FUSE = SynchedEntityData.defineId(SuperTNTEntity.class, EntityDataSerializers.INT);

   public SuperTNTEntity(EntityType<? extends SuperTNTEntity> type, Level level) {
      super(type, level);
      setFuse(320);
      entityData.set(START_FUSE, 320);
   }

   public SuperTNTEntity(EntityType<? extends SuperTNTEntity> type, Level level, double x, double y, double z) {
      this(type, level);
      setPos(x, y, z);
      double angle = level.random.nextDouble() * (float) (Math.PI * 2);
      setDeltaMovement(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02);
      xo = x;
      yo = y;
      zo = z;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(START_FUSE, 0);
   }

   public int getStartLife() {
      return entityData.get(START_FUSE);
   }

   public void setStartFuse(int fuse) {
      entityData.set(START_FUSE, fuse);
   }

   @Override
   public BlockState getBlockState() {
      return WitherStormModBlocks.SUPER_TNT.get().defaultBlockState();
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("StartFuse")) {
         setStartFuse(tag.getInt("StartFuse"));
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("StartFuse", getStartLife());
   }

   @Override
   public void tick() {
      if (!isNoGravity()) {
         setDeltaMovement(getDeltaMovement().add(0.0, -0.04, 0.0));
      }
      move(MoverType.SELF, getDeltaMovement());
      setDeltaMovement(getDeltaMovement().scale(0.98));
      if (onGround()) {
         setDeltaMovement(getDeltaMovement().multiply(0.7, -0.5, 0.7));
      }
      int fuse = getFuse() - 1;
      setFuse(fuse);
      if (fuse <= 0) {
         discard();
         if (!level().isClientSide) {
            explodeSuper();
         }
      } else {
         updateInWaterStateAndDoFluidPushing();
         if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.5, getZ(), 0.0, 0.0, 0.0);
         }
      }
   }

   protected void explodeSuper() {
      level().explode(this, WitherStormModDamageTypes.superTntExplosion(level()), null, getX(), getY(0.0625), getZ(), 32.0F, false, Level.ExplosionInteraction.TNT);
   }
}
