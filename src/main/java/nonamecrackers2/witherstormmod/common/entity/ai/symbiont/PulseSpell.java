package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public final class PulseSpell extends SymbiontSpell {
   /** The original throws up to 1024 clusters; capped here because each one is an entity. */
   private static final int MAX_BLOCKS = 256;

   public PulseSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override public void cast(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      List<LivingEntity> nearby = entity.getNearbyTargets(WitheredSymbiontEntity.PULSE_PREDICATE).toList();
      entity.playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4.0F, 2.0F);
      List<BlockPos> blocks = new ArrayList<>();
      BlockPos centre = entity.blockPosition();
      for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-16, -8, -16), centre.offset(16, 8, 16))) {
         BlockState state = level.getBlockState(pos);
         // Only exposed blocks, so the floor is skimmed rather than hollowed out.
         if (canThrow(state) && level.getBlockEntity(pos) == null && level.getBlockState(pos.above()).isAir()
               && state.getDestroySpeed(level, pos) >= 0) {
            blocks.add(pos.immutable());
         }
      }
      for (int i = 0; i < MAX_BLOCKS && !blocks.isEmpty(); i++) {
         BlockPos pos = blocks.remove(entity.getRandom().nextInt(blocks.size()));
         FallingBlockEntity block = FallingBlockEntity.fall(level, pos, level.getBlockState(pos));
         block.setDeltaMovement(Vec3.atCenterOf(pos).subtract(entity.position()).add(0.0, 2.0, 0.0).normalize().scale(2.0));
         block.hurtMarked = true;
      }
      for (LivingEntity living : nearby) {
         if (!living.isAlive() || living == entity) continue;
         living.setDeltaMovement(living.position().add(0.0, 1.0, 0.0).subtract(entity.position()).normalize().scale(3.0));
         living.hurtMarked = true;
      }
   }

   private static boolean canThrow(BlockState state) {
      return !state.isAir() && state.getFluidState().isEmpty() && !state.is(BlockTags.REPLACEABLE)
         && !state.is(BlockTags.BEACON_BASE_BLOCKS) && !state.is(tag("tainted_blocks"))
         && !state.is(tag("wither_storm_block_blacklist")) && !state.is(tag("wither_storm_small_cluster_blacklist"));
   }

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   @Override public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.getX(), entity.getEyeY(), entity.getZ(), 3, 0.1, 0.1, 0.1, 1.0);
      for (LivingEntity living : entity.getNearbyTargets(WitheredSymbiontEntity.PULSE_PREDICATE).toList()) {
         SpellEffects.puff(level, living, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 1.0, entity.getRandom());
      }
      if (entity.tickCount % 16 == 0) entity.playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4.0F, 0.75F);
   }

   @Override public int getDelay(RandomSource random, float modifier) {
      return Math.max(480, random.nextInt(600)) - Mth.floor(modifier) * 10;
   }
}
