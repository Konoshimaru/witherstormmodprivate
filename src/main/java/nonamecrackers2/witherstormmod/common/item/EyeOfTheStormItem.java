package nonamecrackers2.witherstormmod.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import nonamecrackers2.witherstormmod.common.entity.TentacleSpike;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** The lower the wielder's health, the likelier a hit raises rings of tentacle spikes. */
public class EyeOfTheStormItem extends SwordItem {
   public EyeOfTheStormItem(Properties properties) {
      super(CommandToolTier.EYE_OF_THE_STORM, CommandToolTier.properties(properties)
         .attributes(SwordItem.createAttributes(CommandToolTier.EYE_OF_THE_STORM, 3, -2.4F)));
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity hit, LivingEntity user) {
      boolean creative = user instanceof Player player && player.getAbilities().instabuild;
      if (!user.level().isClientSide && (creative || user.getRandom().nextFloat() > user.getHealth() / user.getMaxHealth())) {
         double low = Math.min(hit.getY(), user.getY());
         double high = Math.max(hit.getY(), user.getY()) + 1.0;
         float facing = (float) Mth.atan2(hit.getZ() - user.getZ(), hit.getX() - user.getX());
         spike(user, hit.getX(), hit.getZ(), low, high, facing, 0);
         for (int i = 0; i < 5; i++) {
            float angle = i / 5.0F * Mth.TWO_PI + facing;
            for (int j = 0; j < 2; j++) {
               spike(user, hit.getX() + Mth.cos(angle) * (j + 1), hit.getZ() + Mth.sin(angle) * (j + 1), low, high, angle,
                  (j + 1) * 5 + user.getRandom().nextInt(4) - 2);
            }
         }
      }
      return true;
   }

   private static void spike(LivingEntity owner, double x, double z, double low, double high, float angle, int delay) {
      Level level = owner.level();
      BlockPos pos = BlockPos.containing(x, high, z);
      do {
         BlockPos below = pos.below();
         if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            double top = 0.0;
            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getCollisionShape(level, pos);
            if (!state.isAir() && !shape.isEmpty()) top = shape.max(Direction.Axis.Y);
            TentacleSpike spike = WitherStormModEntityTypes.TENTACLE_SPIKE.get().create(level);
            if (spike == null) return;
            spike.setPos(x, pos.getY() + top, z);
            spike.setUp(owner, angle, delay);
            level.addFreshEntity(spike);
            return;
         }
         pos = below;
      } while (pos.getY() >= Mth.floor(low) - 1);
   }
}
