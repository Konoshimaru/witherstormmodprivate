package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffect;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

/** Read-only beacon status plus one server-authoritative effect-cycle action. */
public final class SuperBeaconMenu extends AbstractContainerMenu {
   private final AbstractSuperBeaconBlockEntity beacon;
   private final ContainerData data;

   public SuperBeaconMenu(int id, Inventory inventory) {
      this(id, inventory, null, new SimpleContainerData(6));
   }

   public SuperBeaconMenu(int id, Inventory inventory, AbstractSuperBeaconBlockEntity beacon) {
      this(id, inventory, beacon, createData(beacon));
   }

   private SuperBeaconMenu(int id, Inventory inventory, AbstractSuperBeaconBlockEntity beacon, ContainerData data) {
      super(WitherStormModMenuTypes.SUPER_BEACON.get(), id);
      this.beacon = beacon;
      this.data = data;
      this.addDataSlots(data);
   }

   private static ContainerData createData(AbstractSuperBeaconBlockEntity beacon) {
      if (beacon == null) {
         return new SimpleContainerData(5);
      }
      return new ContainerData() {
         @Override
         public void set(int index, int value) {
         }

         @Override
         public int get(int index) {
            return switch (index) {
               case 0 -> beacon.getEffect() == null ? -1
                  : BuiltInRegistries.MOB_EFFECT.getId(beacon.getEffect().value());
               case 1 -> beacon.getBeaconLevel();
               case 2 -> beacon.isActive() ? 1 : 0;
               case 3 -> beacon instanceof SuperSupportBeaconBlockEntity support && support.getColor() != null
                  ? support.getColor().ordinal() : -1;
               case 4 -> beacon.getValidEffects().size();
               case 5 -> beacon.getPoweringUpTicks();
               default -> 0;
            };
         }

         @Override
         public int getCount() {
            return 6;
         }
      };
   }

   @Override
   public ItemStack quickMoveStack(Player player, int index) {
      // The beacon screen has no inventory slots; its only interaction is the
      // server-authoritative menu button handled below.
      return ItemStack.EMPTY;
   }

   @Override
   public boolean clickMenuButton(Player player, int buttonId) {
      if (this.beacon == null || !this.stillValid(player)) {
         return false;
      }
      if (buttonId == 0) {
         this.beacon.cycleEffect();
         return true;
      }
      if (buttonId == 1) {
         return this.beacon.startPowerUpSequence();
      }
      return false;
   }

   @Override
   public boolean stillValid(Player player) {
      return this.beacon == null || (!this.beacon.isRemoved()
         && player.distanceToSqr(this.beacon.getBlockPos().getX() + 0.5D,
            this.beacon.getBlockPos().getY() + 0.5D,
            this.beacon.getBlockPos().getZ() + 0.5D) <= 64.0D);
   }

   public int getPoweringUpTicks() {
      return this.data.get(5);
   }

   public boolean isPoweringUp() {
      return this.getPoweringUpTicks() > 0;
   }

   public boolean isActive() {
      return this.data.get(2) != 0;
   }

   public int getBeaconLevel() {
      return this.data.get(1);
   }

   public int getSelectedEffectId() {
      return this.data.get(0);
   }

   public int getEffectCount() {
      return this.data.get(4);
   }

   public int getSupportColorId() {
      return this.data.get(3);
   }

   public boolean isSupportBeacon() {
      return this.getSupportColorId() >= 0;
   }

   public Component getSelectedEffectName() {
      int id = this.getSelectedEffectId();
      MobEffect effect = id < 0 ? null : BuiltInRegistries.MOB_EFFECT.byId(id);
      ResourceLocation key = effect == null ? null : BuiltInRegistries.MOB_EFFECT.getKey(effect);
      return key == null ? Component.translatable("gui.witherstormmod.super_beacon.effect_none")
         : Component.translatable("effect." + key.getNamespace() + "." + key.getPath());
   }

   public Component getSupportColorName() {
      String color = switch (this.getSupportColorId()) {
         case 0 -> "aqua";
         case 1 -> "green";
         case 2 -> "gray";
         case 3 -> "red";
         default -> "unknown";
      };
      return Component.translatable("gui.witherstormmod.super_beacon.color." + color);
   }
}
