package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.tags.WitherStormModBlockTags;

public class SuperSupportBeaconBlockEntity extends AbstractSuperBeaconBlockEntity {
   private SuperBeaconBlockEntity.Color color;
   private BlockPos connectedBeacon;

   public SuperSupportBeaconBlockEntity(BlockPos pos, BlockState state) {
      super(WitherStormModBlockEntityTypes.SUPER_SUPPORT_BEACON.get(), pos, state);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level == null || this.level.isClientSide) {
         return;
      }
      SuperBeaconBlockEntity.Color nextColor = this.findBaseColor();
      BlockPos nextBeacon = this.findNearbyBeacon();
      // The reference keeps the last registered position when the main beacon
      // is temporarily unavailable; it only replaces the link after finding a
      // new valid main beacon. The copied level/working-area values likewise
      // update only while that linked block entity is available.
      BlockPos nextConnectedBeacon = nextBeacon != null ? nextBeacon : this.connectedBeacon;
      int nextBeaconLevel = this.beaconLevel;
      boolean nextShowWorkingArea = this.showWorkingArea;
      if (nextBeacon != null
            && this.level.getBlockEntity(nextBeacon) instanceof SuperBeaconBlockEntity beacon) {
         nextBeaconLevel = beacon.getBeaconLevel();
         nextShowWorkingArea = beacon.showWorkingArea();
      }
      boolean nextActive = nextColor != null && nextBeacon != null;

      if (nextColor != this.color || !java.util.Objects.equals(nextConnectedBeacon, this.connectedBeacon)
            || nextActive != this.isActive || nextBeaconLevel != this.beaconLevel
            || nextShowWorkingArea != this.showWorkingArea) {
         boolean wasActive = this.isActive;
         this.color = nextColor;
         this.connectedBeacon = nextConnectedBeacon;
         this.isActive = nextActive;
         this.beaconLevel = nextBeaconLevel;
         this.showWorkingArea = nextShowWorkingArea;
         if (this.effect != null && !this.getValidEffects().contains(this.effect)) {
            this.effect = null;
         }
         if (this.effect == null && nextActive && !this.getValidEffects().isEmpty()) {
            this.effect = this.getValidEffects().get(0);
         }
         if (!wasActive && this.isActive) {
            this.activate();
         } else if (wasActive && !this.isActive) {
            this.deactivate();
         }
         this.markUpdated();
      }
   }

   @Override
   public boolean startPowerUpSequence() {
      if (this.level == null || this.connectedBeacon == null
            || !(this.level.getBlockEntity(this.connectedBeacon) instanceof SuperBeaconBlockEntity main)) {
         return false;
      }
      return main.startPowerUpSequence();
   }

   /** Called by the linked main beacon as part of its power-up sequence. */
   public boolean startPowerUpAnimationFromMain() {
      return this.startPowerUpSequenceLocal();
   }

   private boolean startPowerUpSequenceLocal() {
      return super.startPowerUpSequence();
   }

   private SuperBeaconBlockEntity.Color findBaseColor() {
      BlockPos below = this.getBlockPos().below();
      for (SuperBeaconBlockEntity.Color candidate : SuperBeaconBlockEntity.Color.values()) {
         net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag = switch (candidate) {
            case AQUA -> WitherStormModBlockTags.AQUA_SUPPORT_BASE;
            case GREEN -> WitherStormModBlockTags.GREEN_SUPPORT_BASE;
            case GRAY -> WitherStormModBlockTags.GRAY_SUPPORT_BASE;
            case RED -> WitherStormModBlockTags.RED_SUPPORT_BASE;
         };

         boolean valid = true;
         for (int x = -1; x <= 1 && valid; x++) {
            for (int z = -1; z <= 1; z++) {
               if (!this.level.getBlockState(below.offset(x, 0, z)).is(tag)) {
                  valid = false;
                  break;
               }
            }
         }
         if (valid) {
            return candidate;
         }
      }
      return null;
   }

   private BlockPos findNearbyBeacon() {
      BlockPos origin = this.getBlockPos();
      for (int x = origin.getX() - 5; x <= origin.getX() + 5; x++) {
         for (int y = origin.getY() - 5; y <= origin.getY() + 5; y++) {
            for (int z = origin.getZ() - 5; z <= origin.getZ() + 5; z++) {
               BlockPos candidate = new BlockPos(x, y, z);
               if (candidate.distSqr(origin) <= 25
                     && this.level.getBlockEntity(candidate) instanceof SuperBeaconBlockEntity beacon
                     // The reference validates the registered support link; beacon
                     // level affects the copied effect strength, not link discovery.
                     && beacon.isConnected(origin)) {
                  return candidate.immutable();
               }
            }
         }
      }
      return null;
   }

   @Override
   protected void applyEffect(ServerLevel level) {
      if (!this.isActive || this.effect == null || this.connectedBeacon == null || this.color == null) {
         return;
      }
      Vec3 center = Vec3.atCenterOf(this.connectedBeacon);
      float beaconAngle = angleBetween(this.getBlockPos(), this.connectedBeacon);
      for (ServerPlayer player : level.players()) {
         double dx = player.getX() - center.x;
         double dz = player.getZ() - center.z;
         // The original support effect has no distance cutoff; the linked
         // beacon's position and this support's 90-degree sector define coverage.
         float playerAngle = (float) (Mth.atan2(dx, dz) * (180.0 / Math.PI));
         float difference = Mth.wrapDegrees(beaconAngle - playerAngle);
         if (Math.abs(difference) <= 45.0F) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
               this.effect, 205, Math.max(0, this.beaconLevel - 1), true, true));
         }
      }
   }

   public static float angleBetween(BlockPos support, BlockPos main) {
      Vec3 from = Vec3.atCenterOf(support);
      Vec3 to = Vec3.atCenterOf(main);
      return (float) (Mth.atan2(from.x - to.x, from.z - to.z) * (180.0 / Math.PI));
   }

   @Override
   public void setShowWorkingArea(boolean showWorkingArea) {
      if (this.level != null && this.connectedBeacon != null
            && this.level.getBlockEntity(this.connectedBeacon) instanceof SuperBeaconBlockEntity main
            && main.showWorkingArea() != showWorkingArea) {
         main.setShowWorkingArea(showWorkingArea);
      }
      super.setShowWorkingArea(showWorkingArea);
   }

   public SuperBeaconBlockEntity.Color getColor() {
      return this.color;
   }

   public BlockPos getConnectedBeacon() {
      return this.connectedBeacon;
   }

   public SuperBeaconBlockEntity getConnectedBeaconEntity() {
      return this.level != null && this.connectedBeacon != null
         && this.level.getBlockEntity(this.connectedBeacon) instanceof SuperBeaconBlockEntity main
            ? main : null;
   }

   /** Matches the reference's temporary raised connector during Storm resummoning. */
   public BlockPos getBeamPos() {
      SuperBeaconBlockEntity main = this.getConnectedBeaconEntity();
      if (this.connectedBeacon != null && main != null && this.color != null
            && main.getResummonTicks() > this.getResummonThreshold()) {
         return this.connectedBeacon.above(3);
      }
      return this.connectedBeacon;
   }

   @Override
   protected boolean shouldDoActivatedAnim() {
      SuperBeaconBlockEntity main = this.getConnectedBeaconEntity();
      return super.shouldDoActivatedAnim() || (main != null && this.color != null
         && main.getResummonTicks() > this.getResummonThreshold());
   }

   protected int getResummonThreshold() {
      return this.color == null ? Integer.MAX_VALUE : 60 + this.color.ordinal() * 40;
   }

   @Override
   public float getThickness() {
      return 0.15F;
   }

   @Override
   public float getOuterThickness() {
      return 0.20F;
   }

   @Override
   public List<Holder<MobEffect>> getValidEffects() {
      if (this.color == null) {
         return List.of();
      }
      return switch (this.color) {
         case AQUA -> List.of(MobEffects.NIGHT_VISION, MobEffects.WATER_BREATHING, MobEffects.DIG_SPEED);
         case GREEN -> List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DOLPHINS_GRACE, MobEffects.JUMP);
         case GRAY -> List.of(MobEffects.DAMAGE_BOOST, MobEffects.INVISIBILITY, MobEffects.FIRE_RESISTANCE);
         case RED -> List.of(MobEffects.DAMAGE_RESISTANCE, MobEffects.REGENERATION, MobEffects.SATURATION);
      };
   }

   public int[] getBeamColor() {
      return this.color == null ? new int[]{255, 255, 255}
         : new int[]{this.color.red(), this.color.green(), this.color.blue()};
   }

   @Override
   protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      this.saveBeaconData(tag);
      tag.putInt("SupportColor", this.color == null ? -1 : this.color.ordinal());
      if (this.connectedBeacon != null) {
         tag.putLong("ConnectedBeacon", this.connectedBeacon.asLong());
      }
   }

   @Override
   protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.loadBeaconData(tag);
      int colorId = tag.getInt("SupportColor");
      this.color = colorId >= 0 && colorId < SuperBeaconBlockEntity.Color.values().length
         ? SuperBeaconBlockEntity.Color.values()[colorId] : null;
      this.connectedBeacon = tag.contains("ConnectedBeacon")
         ? BlockPos.of(tag.getLong("ConnectedBeacon")) : null;
   }
}
