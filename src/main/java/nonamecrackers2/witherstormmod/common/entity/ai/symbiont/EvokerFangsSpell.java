package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;

public final class EvokerFangsSpell extends SymbiontSpell {
   public EvokerFangsSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }
   @Override public void cast(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      LivingEntity aim = entity.getRandomNearbyTargetOrFallback(target, WitheredSymbiontEntity.TARGET_PREDICATE);
      double minHeight = Math.min(aim.getY(), entity.getY()) - 2.0D;
      double maxHeight = Math.max(aim.getY(), entity.getY()) + 2.0D;
      int fangsPerRing = 8;
      double expansionRate = 3.0D + entity.getRandom().nextDouble();
      for (int ring = 0; ring < 16; ring++) {
         double radius = 1.5D + ring * expansionRate;
         fangsPerRing += 4;
         double increment = Math.PI * 2.0D / fangsPerRing;
         for (int fang = 0; fang < fangsPerRing; fang++) {
            double angle = fang * increment;
            createFang(level, entity.getX() + Math.cos(angle) * radius,
               entity.getZ() + Math.sin(angle) * radius, minHeight, maxHeight, (float)angle, fang + 2);
         }
      }
   }
   private void createFang(ServerLevel level, double x, double z, double minHeight,
         double maxHeight, float yaw, int delay) {
      BlockPos pos = BlockPos.containing(x, maxHeight, z);
      double surfaceOffset = 0.0D;
      while (pos.getY() >= Mth.floor(minHeight) - 1) {
         BlockPos below = pos.below();
         BlockState belowState = level.getBlockState(below);
         if (belowState.isFaceSturdy(level, below, Direction.UP)) {
            if (!level.isEmptyBlock(pos)) {
               VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
               if (!shape.isEmpty()) surfaceOffset = shape.max(Direction.Axis.Y);
            }
            level.addFreshEntity(new EvokerFangs(level, x, pos.getY() + surfaceOffset, z, yaw, delay, entity));
            return;
         }
         pos = below;
      }
   }
   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(60, random.nextInt(100)) - Mth.floor(modifier) * 10;
   }
}
