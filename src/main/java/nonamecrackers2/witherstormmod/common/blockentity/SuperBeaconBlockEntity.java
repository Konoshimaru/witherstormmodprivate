package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;

public class SuperBeaconBlockEntity extends AbstractSuperBeaconBlockEntity {
   public static final int EFFECT_RADIUS = 128;
   private static final int EFFECT_DURATION = 505;
   private final Map<Color, BlockPos> connected = new EnumMap<>(Color.class);
   private int supportScanCooldown;

   public SuperBeaconBlockEntity(BlockPos pos, BlockState state) {
      super(WitherStormModBlockEntityTypes.SUPER_BEACON.get(), pos, state);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level == null || this.level.isClientSide) {
         return;
      }

      int nextLevel = this.calculateBeaconLevel();
      if (nextLevel != this.beaconLevel) {
         this.beaconLevel = nextLevel;
         this.isActive = nextLevel > 0;
         if (this.effect == null && this.isActive) {
            this.cycleEffect();
         }
         this.markUpdated();
      }

      if (--this.supportScanCooldown <= 0) {
         this.supportScanCooldown = 20;
         this.scanSupportBeacons();
      }
   }

   private int calculateBeaconLevel() {
      int level = 0;
      BlockPos origin = this.getBlockPos();
      for (int layer = 1; layer <= 4; layer++) {
         int y = origin.getY() - layer;
         if (y < this.level.getMinBuildHeight()) {
            break;
         }

         boolean complete = true;
         for (int x = origin.getX() - layer; x <= origin.getX() + layer && complete; x++) {
            for (int z = origin.getZ() - layer; z <= origin.getZ() + layer; z++) {
               BlockState state = this.level.getBlockState(new BlockPos(x, y, z));
               if (layer == 1 ? !state.is(WitherStormModBlockTags.WITHERED_BEACON_BASE)
                     : !state.is(BlockTags.BEACON_BASE_BLOCKS)) {
                  complete = false;
                  break;
               }
            }
         }
         if (!complete) {
            break;
         }
         level = layer;
      }
      return level;
   }

   private void scanSupportBeacons() {
      this.connected.entrySet().removeIf(entry -> {
         BlockPos pos = entry.getValue();
         if (!(this.level.getBlockEntity(pos) instanceof SuperSupportBeaconBlockEntity support)) {
            return true;
         }
         return support.isRemoved() || !support.isActive() || support.getColor() != entry.getKey();
      });

      BlockPos origin = this.getBlockPos();
      for (int x = origin.getX() - 5; x <= origin.getX() + 5; x++) {
         for (int y = origin.getY() - 5; y <= origin.getY() + 5; y++) {
            for (int z = origin.getZ() - 5; z <= origin.getZ() + 5; z++) {
               BlockPos pos = new BlockPos(x, y, z);
               if (pos.distSqr(origin) > 25) {
                  continue;
               }
               if (this.level.getBlockEntity(pos) instanceof SuperSupportBeaconBlockEntity support
                     && support.isActive() && support.getColor() != null) {
                  this.connected.putIfAbsent(support.getColor(), pos.immutable());
               }
            }
         }
      }
   }

   public boolean isConnected(BlockPos pos) {
      return this.connected.containsValue(pos);
   }

   public Map<Color, BlockPos> getConnected() {
      return Map.copyOf(this.connected);
   }

   @Override
   protected void applyEffect(ServerLevel level) {
      if (this.effect == null || this.beaconLevel <= 0) {
         return;
      }
      Vec3 center = Vec3.atCenterOf(this.getBlockPos());
      for (Player player : level.players()) {
         if (player.distanceToSqr(center) <= (double) EFFECT_RADIUS * EFFECT_RADIUS) {
            player.addEffect(new MobEffectInstance(this.effect, EFFECT_DURATION, this.beaconLevel - 1, true, true));
         }
      }
   }

   @Override
   public List<Holder<MobEffect>> getValidEffects() {
      return List.of(
         MobEffects.DAMAGE_BOOST,
         MobEffects.DAMAGE_RESISTANCE,
         MobEffects.DIG_SPEED,
         MobEffects.JUMP,
         MobEffects.MOVEMENT_SPEED,
         MobEffects.NIGHT_VISION,
         MobEffects.REGENERATION,
         MobEffects.SATURATION
      );
   }

   @Override
   protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      this.saveBeaconData(tag);
   }

   @Override
   protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.loadBeaconData(tag);
   }

   public enum Color {
      AQUA(255, 255, 255),
      GREEN(26, 255, 0),
      GRAY(255, 255, 255),
      RED(240, 39, 7);

      private final int red;
      private final int green;
      private final int blue;

      Color(int red, int green, int blue) {
         this.red = red;
         this.green = green;
         this.blue = blue;
      }

      public int red() { return this.red; }
      public int green() { return this.green; }
      public int blue() { return this.blue; }
   }
}
