package nonamecrackers2.witherstormmod.common.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModDamageTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

/**
 * A primed Formidibomb. The crater logic follows the original, with these differences: no item drops from the
 * destroyed blocks, no screen shake packets, and particles/sounds are sent from the server.
 */
public class FormidibombEntity extends PrimedTnt implements nonamecrackers2.witherstormmod.common.util.IFormidibomb {
   private static final EntityDataAccessor<Integer> START_FUSE = SynchedEntityData.defineId(FormidibombEntity.class, EntityDataSerializers.INT);
   @Nullable
   private LivingEntity bombOwner;

   public FormidibombEntity(EntityType<? extends FormidibombEntity> type, Level level) {
      super(type, level);
      initiateFuse(1200);
   }

   public FormidibombEntity(Level level, double x, double y, double z, @Nullable LivingEntity owner, @Nullable BlockState state) {
      this(nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes.FORMIDIBOMB.get(), level);
      setPos(x, y, z);
      double angle = level.random.nextDouble() * (float) (Math.PI * 2);
      setDeltaMovement(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02);
      xo = x;
      yo = y;
      zo = z;
      this.bombOwner = owner;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(START_FUSE, 0);
   }

   public void initiateFuse(int fuse) {
      setFuse(fuse);
      entityData.set(START_FUSE, fuse);
   }

   public void copyFuse(int fuse, int startFuse) {
      setFuse(fuse);
      entityData.set(START_FUSE, startFuse);
   }

   @Override
   public int getFuseLife() {
      return getFuse();
   }

   @Override
   public int getStartFuse() {
      return entityData.get(START_FUSE);
   }

   @Override
   public BlockState getBlockState() {
      return WitherStormModBlocks.FORMIDIBOMB.get().defaultBlockState();
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("StartFuse")) {
         entityData.set(START_FUSE, tag.getInt("StartFuse"));
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("StartFuse", getStartFuse());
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
            explode(level(), bombOwner, 48 + level().random.nextInt(9), 3, getX(), getY(), getZ());
            // Original: players within 100 blocks of a live bomb get a longer, stronger shake.
            if (level() instanceof ServerLevel blastLevel) {
               net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(blastLevel, null, getX(), getY(), getZ(), 100.0,
                  new nonamecrackers2.witherstormmod.common.network.ShakeScreenPayload(480.0F, 24.0F));
            }
         }
         return;
      }
      updateInWaterStateAndDoFluidPushing();
      if (level().isClientSide) {
         int start = Math.max(1, getStartFuse());
         float progress = 1.0F - (float) fuse / (float) start;
         float radius = progress < 0.5F ? 3.0F * (1.0F - progress) : 1.5F;
         float speed = progress < 0.5F ? 0.1F * (1.0F - 2.0F * progress) : 0.8F * (progress - 0.5F);
         for (int i = 0; i < 6; i++) {
            double x = (random.nextFloat() * 2.0 - 1.0) * radius;
            double y = (random.nextFloat() * 2.0 - 1.0) * radius;
            double z = (random.nextFloat() * 2.0 - 1.0) * radius;
            Vec3 delta = new Vec3(x, y, z).scale(speed);
            if (progress > 0.5F) {
               delta = delta.reverse();
            }
            level().addParticle(nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes.COMMAND_BLOCK.get(), getX() + x, getY() + 0.5 + y, getZ() + z, -delta.x, -delta.y, -delta.z);
         }
      }
   }

   public static DamageSource formidibomb(Level level, @Nullable Entity entity) {
      return entity != null
         ? WitherStormModDamageTypes.source(level.registryAccess(), WitherStormModDamageTypes.PLAYER_FORMIDIBOMB, entity)
         : WitherStormModDamageTypes.source(level.registryAccess(), WitherStormModDamageTypes.FORMIDIBOMB);
   }

   /** Merges drops into stacks of up to 16, as the original does. */
   private static void addDrop(java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.world.item.ItemStack, BlockPos>> drops,
                               net.minecraft.world.item.ItemStack stack, BlockPos pos) {
      for (int i = 0; i < drops.size() && !stack.isEmpty(); i++) {
         net.minecraft.world.item.ItemStack held = drops.get(i).getFirst();
         if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(held, stack)) {
            int moved = Math.min(stack.getCount(), Math.max(0, Math.min(16, held.getMaxStackSize()) - held.getCount()));
            held.grow(moved);
            stack.shrink(moved);
         }
      }
      if (!stack.isEmpty()) drops.add(com.mojang.datafixers.util.Pair.of(stack, pos));
   }

   public static void explode(Level level, @Nullable Entity source, int radius, int squish, double x, double y, double z) {
      if (!(level instanceof ServerLevel server)) return;
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayersInDimension(server,
         new nonamecrackers2.witherstormmod.common.network.FormidibombBlastPayload(x, y, z));
      server.playSound(null, x, y, z, WitherStormModSoundEvents.TREMBLE.get(), SoundSource.BLOCKS, 32.0F, 1.0F);
      server.sendParticles(ParticleTypes.POOF, x, y, z, 700, 4.0, 4.0, 4.0, 0.5);
      server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 50, 12.0, 12.0, 12.0, 0.0);
      float diameter = radius * 2.0F;
      AABB area = new AABB(x - diameter - 1.0, y - diameter - 1.0, z - diameter - 1.0, x + diameter + 1.0, y + diameter + 1.0, z + diameter + 1.0);
      for (WitherStormEntity storm : level.getEntitiesOfClass(WitherStormEntity.class, area.inflate(200.0))) {
         if (storm.canBeFormidibombed(true)) storm.onFormidibombed();
      }
      ExplosionDamageCalculator explosionContext = source == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(source);
      Explosion explosion = new Explosion(level, source, formidibomb(level, source), explosionContext, x, y, z,
         (float) radius, true, Explosion.BlockInteraction.DESTROY, ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE);
      java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.world.item.ItemStack, BlockPos>> drops = new java.util.ArrayList<>();
      for (int i = -radius; i < radius; i++) {
         for (int j = -radius; j < radius; j++) {
            for (int k = -radius; k < radius; k++) {
               if (Mth.sqrt((float) (i * i + j * j * squish + k * k)) >= (float) radius) continue;
               int thickness = level.random.nextInt(2);
               for (int l = -thickness; l <= thickness; l++) {
                  BlockPos pos = BlockPos.containing(i + x, j + y - l, k + z);
                  BlockState state = level.getBlockState(pos);
                  if (state.isAir()) continue;
                  FluidState fluid = level.getFluidState(pos);
                  // Match the original explosion pipeline: block-specific drop eligibility,
                  // explosion-context resistance, and the block's own explosion callback.
                  if (state.canDropFromExplosion(level, pos, explosion)) {
                     net.minecraft.world.level.block.entity.BlockEntity tile = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
                     net.minecraft.world.level.storage.loot.LootParams.Builder loot =
                        new net.minecraft.world.level.storage.loot.LootParams.Builder(server)
                           .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                           .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, net.minecraft.world.item.ItemStack.EMPTY)
                           .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.EXPLOSION_RADIUS, (float) radius)
                           .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY, tile)
                           .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, source);
                     for (net.minecraft.world.item.ItemStack drop : state.getDrops(loot)) addDrop(drops, drop, pos.immutable());
                  }
                  float resistance = radius * (0.7F + level.random.nextFloat() * 0.6F);
                  java.util.Optional<Float> blockResistance = explosionContext.getBlockExplosionResistance(explosion, level, pos, state, fluid);
                  if (blockResistance.isPresent()) {
                     resistance -= (blockResistance.get() + 0.3F)
                        * (nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.LOWER_BLOCK_RESISTANCE.get() ? 0.01F : 0.3F);
                  }
                  if (resistance <= 0.0F || !explosionContext.shouldBlockExplode(explosion, level, pos, state, resistance)) continue;
                  state.onBlockExploded(level, pos, explosion);
                  if (level.random.nextInt(3) == 0 && level.getBlockState(pos).isAir()
                        && level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
                     level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
                  }
               }
            }
         }
      }
      Vec3 center = new Vec3(x, y, z);
      List<Entity> entities = level.getEntities(null, area);
      net.neoforged.neoforge.event.EventHooks.onExplosionDetonate(level, explosion, entities, diameter);
      for (Entity target : entities) {
         if (target.ignoreExplosion(explosion)) continue;
         double distance = Math.sqrt(target.distanceToSqr(center)) / diameter;
         if (distance > 1.0) continue;
         double dx = target.getX() - x;
         double dy = (target instanceof PrimedTnt ? target.getY() : target.getEyeY()) - y;
         double dz = target.getZ() - z;
         double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
         if (length == 0.0) continue;
         dx /= length;
         dy /= length;
         dz /= length;
         double power = (1.0 - distance) * Explosion.getSeenPercent(center, target);
         target.hurt(formidibomb(level, source), (float) ((int) ((power * power + power) / 2.0 * 7.0 * diameter + 1.0)));
         if (target instanceof LivingEntity living) {
            power *= 1.0 - living.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
         }
         target.setDeltaMovement(target.getDeltaMovement().add(dx * (power + radius), dy * (power + radius), dz * (power + radius)));
         target.hurtMarked = true;
      }
      // Dropped after the entity pass, as in the original, so the blast cannot destroy its own drops.
      for (var drop : drops) net.minecraft.world.level.block.Block.popResource(level, drop.getSecond(), drop.getFirst());
   }
}
