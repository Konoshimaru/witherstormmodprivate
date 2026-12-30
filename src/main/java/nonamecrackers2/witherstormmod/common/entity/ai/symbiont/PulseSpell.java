package nonamecrackers2.witherstormmod.common.entity.ai.symbiont;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SpellType;
import nonamecrackers2.witherstormmod.api.common.ai.symbiont.SymbiontSpell;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
import nonamecrackers2.witherstormmod.common.network.PlayerMotionPayload;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;

public final class PulseSpell extends SymbiontSpell {
   private static final int MAX_BLOCKS = 1024;
   private static final Predicate<BlockState> CAN_BE_THROWN = PulseSpell::canThrow;

   public PulseSpell(WitheredSymbiontEntity entity, SpellType type) { super(entity, type); }

   @Override
   public void cast(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;

      List<LivingEntity> nearbyEntities = entity.getNearbyTargets(WitheredSymbiontEntity.PULSE_PREDICATE).toList();
      List<BlockPos> nearbyBlocks = getNearbyBlocks(level);
      entity.playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4.0F, 2.0F);

      for (BlockPos pos : nearbyBlocks) {
         BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
         if (cluster == null) continue;

         cluster.populateWithRadius(pos, 1.0F, false, CAN_BE_THROWN);
         cluster.setTime(100);
         cluster.setShouldCrumble(false);
         int rotationDelta = entity.getRandom().nextInt(129) - 64;
         cluster.setRotationDelta(rotationDelta * 0.0625F, rotationDelta * 0.0625F);
         cluster.setNoGravity(false);
         cluster.setPhysics(true);

         Vec3 deltaMovement = new Vec3(
            pos.getX() + entity.getRandom().nextInt(4) - entity.getX(),
            pos.getY() + entity.getRandom().nextInt(4) - entity.getY(),
            pos.getZ() + entity.getRandom().nextInt(4) - entity.getZ()
         ).normalize().scale(2.0D);
         cluster.setDeltaMovement(deltaMovement);
         level.addFreshEntity(cluster);
      }

      for (LivingEntity living : nearbyEntities) {
         if (!living.isAlive() || living == entity) continue;

         Vec3 deltaMovement = new Vec3(
            living.getX() - entity.getX(),
            living.getY() + 1.0D - entity.getY(),
            living.getZ() - entity.getZ()
         ).normalize().scale(3.0D);
         living.setDeltaMovement(deltaMovement);
         if (living instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new PlayerMotionPayload(deltaMovement));
         }
      }
   }

   private List<BlockPos> getNearbyBlocks(ServerLevel level) {
      List<BlockPos> nearbyBlocks = new ArrayList<>();
      BlockPos centre = entity.blockPosition();
      int blockCount = 0;

      // Preserve the reference's deterministic x/y/z scan order and first-1024 cap.
      for (int x = -16; x <= 16; x++) {
         for (int y = -8; y <= 8; y++) {
            for (int z = -16; z <= 16; z++) {
               if (blockCount >= MAX_BLOCKS) break;
               BlockPos pos = centre.offset(x, y, z);
               if (!CAN_BE_THROWN.test(level.getBlockState(pos))) continue;
               nearbyBlocks.add(pos.immutable());
               blockCount++;
            }
         }
      }
      return nearbyBlocks;
   }

   private static boolean canThrow(BlockState state) {
      return !state.isAir()
         && state.getFluidState().isEmpty()
         && !state.is(tag("tainted_blocks"))
         && !state.is(tag("wither_storm_block_blacklist"))
         && !state.is(tag("wither_storm_small_cluster_blacklist"))
         && !state.is(BlockTags.REPLACEABLE)
         && !state.is(BlockTags.BEACON_BASE_BLOCKS)
         && !state.is(WitherStormModBlockTags.RED_SUPPORT_BASE)
         && !state.is(WitherStormModBlockTags.GREEN_SUPPORT_BASE)
         && !state.is(WitherStormModBlockTags.AQUA_SUPPORT_BASE)
         && !state.is(WitherStormModBlockTags.GRAY_SUPPORT_BASE)
         && !state.is(WitherStormModBlockTags.WITHERED_BEACON_BASE);
   }

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   @Override
   public void doCasting(LivingEntity target) {
      if (!(entity.level() instanceof ServerLevel level)) return;
      level.sendParticles(WitherStormModParticleTypes.COMMAND_BLOCK.get(), entity.getX(), entity.getEyeY(), entity.getZ(),
         3, 0.1, 0.1, 0.1, 1.0);
      for (LivingEntity living : entity.getNearbyTargets(WitheredSymbiontEntity.PULSE_PREDICATE).toList()) {
         SpellEffects.puff(level, living, WitherStormModParticleTypes.COMMAND_BLOCK.get(), 1.0, entity.getRandom());
      }
      if (entity.tickCount % 16 == 0) {
         entity.playSound(WitherStormModSoundEvents.COMMAND_BLOCK_ACTIVATES.get(), 4.0F, 0.75F);
      }
   }

   @Override
   public int getDelay(RandomSource random, float modifier) {
      return Math.max(480, random.nextInt(600)) - Mth.floor(modifier) * 10;
   }
}
