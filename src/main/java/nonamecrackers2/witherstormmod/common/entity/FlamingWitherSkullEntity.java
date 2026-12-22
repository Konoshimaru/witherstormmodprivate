package nonamecrackers2.witherstormmod.common.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/** The storm's "super shot": a slow, burning skull that explodes on impact. Only a sword can knock it away. */
public class FlamingWitherSkullEntity extends AbstractHurtingProjectile {
   public FlamingWitherSkullEntity(EntityType<? extends FlamingWitherSkullEntity> type, Level level) {
      super(type, level);
   }

   public FlamingWitherSkullEntity(EntityType<? extends FlamingWitherSkullEntity> type, Level level, LivingEntity owner, double x, double y, double z) {
      super(type, owner, new Vec3(x, y, z), level);
      this.xPower = x * 0.1;
      this.yPower = y * 0.1;
      this.zPower = z * 0.1;
   }

   public FlamingWitherSkullEntity(Level level, LivingEntity owner, double x, double y, double z) {
      this(WitherStormModEntityTypes.FLAMING_WITHER_SKULL.get(), level, owner, x, y, z);
   }

   @Override
   protected float getInertia() {
      return 0.9F;
   }

   @Override
   public boolean isOnFire() {
      return true;
   }

   @Override
   protected boolean shouldBurn() {
      return false;
   }

   protected ParticleOptions getParticle() {
      return ParticleTypes.FLAME;
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 movement = getDeltaMovement();
      double x = getX() + movement.x + random.nextFloat();
      double y = getY() + movement.y + random.nextFloat();
      double z = getZ() + movement.z + random.nextFloat();
      level().addParticle(getParticle(), x - 0.5, y, z - 0.5, 0.0, 0.0, 0.0);
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      if (level().isClientSide) return;
      Entity victim = result.getEntity();
      if (victim instanceof LivingEntity living && living.getUseItem().is(Items.SHIELD)) {
         explodeAndDiscard();
         return;
      }
      boolean hurt;
      if (getOwner() instanceof LivingEntity owner) {
         hurt = victim.hurt(WitherStormModDamageTypes.source(level().registryAccess(), WitherStormModDamageTypes.FLAMING_WITHER_SKULL, this, owner), 10.0F);
         if (hurt && !victim.isAlive()) {
            owner.heal(10.0F);
         }
      } else {
         hurt = victim.hurt(damageSources().magic(), 8.0F);
      }
      if (hurt && victim instanceof LivingEntity living && level().getDifficulty() != Difficulty.EASY && level().getDifficulty() != Difficulty.PEACEFUL) {
         living.addEffect(new MobEffectInstance(MobEffects.WITHER, 180, 1));
      }
   }

   @Override
   protected void onHit(HitResult result) {
      super.onHit(result);
      if (!level().isClientSide && result.getType() != HitResult.Type.ENTITY) {
         explodeAndDiscard();
      }
   }

   protected double explosionSize() {
      return 5.0 + random.nextInt(2);
   }

   protected void explodeAndDiscard() {
      boolean griefing = level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      playSound(WitherStormModSoundEvents.FLAMING_SKULL_IMPACT.get(), 6.0F, (random.nextFloat() - random.nextFloat()) * -0.2F + 1.0F);
      level().explode(this, getX(), getY(), getZ(), (float) explosionSize(), griefing, Level.ExplosionInteraction.MOB);
      discard();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof LivingEntity attacker) {
         ItemStack item = attacker.getMainHandItem();
         if (!item.isEmpty() && item.getItem() instanceof SwordItem) {
            boolean hurt = super.hurt(source, amount);
            if (hurt && !level().isClientSide) {
               item.hurtAndBreak(120 + random.nextInt(140), attacker, EquipmentSlot.MAINHAND);
            }
            return hurt;
         }
      }
      return false;
   }
}
