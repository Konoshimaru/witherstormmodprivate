package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;

public final class WitherSkullsSpell extends SymbiontSpell {
   public WitherSkullsSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }
   @Override public void cast(LivingEntity target) { }
   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      if (entity.tickCount % (entity.shouldIncreaseDifficulty() ? 10 : 20) != 0) return;
      int elapsed = type.spellTime() - entity.getSpellCastingTime();
      double radius = 2.0D;
      float angle = elapsed * 0.08F;
      float targetAngle = (float)Math.atan2(target.getX() - entity.getX(), target.getZ() - entity.getZ());
      float offset = 1.5707964F;
      double xOffset = Mth.sin(offset - targetAngle) * radius;
      double zOffset = Mth.cos(offset - targetAngle) * radius;
      double rawX = Mth.sin(angle) * Mth.sin(offset * 2.0F - targetAngle) * radius;
      double rawY = Mth.cos(angle) * radius;
      double rawZ = Mth.sin(angle) * Mth.cos(offset * 2.0F - targetAngle) * radius;
      double x = entity.getX() + xOffset + rawX;
      double y = entity.getEyeY() + rawY;
      double z = entity.getZ() + zOffset + rawZ;
      Vec3 delta = new Vec3(x, y, z).subtract(target.getEyePosition()).normalize().scale(-2.5D);
      WitherSkull skull = new WitherSkull(level, entity, delta.x, delta.y, delta.z);
      skull.setPos(x, y, z);
      if (entity.getRandom().nextInt(11) == 1) skull.setDangerous(true);
      level.addFreshEntity(skull);
      level.playSound(null, x, y, z, SoundEvents.WITHER_SHOOT, entity.getSoundSource(), 4.0F, 1.0F);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 20, 0.1, 0.1, 0.1, 0.01);
      level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), x, y, z, 20, 0.1, 0.1, 0.1, 0.2);
   }
   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(440, random.nextInt(580)) - Mth.floor(modifier) * 10;
   }
}
