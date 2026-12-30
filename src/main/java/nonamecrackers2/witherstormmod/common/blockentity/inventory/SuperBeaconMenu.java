package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

/**
 * The original Withered Beacon menu is a control screen rather than an item
 * container. Its data slots keep the client display in sync while all changes
 * are validated and applied by the server.
 */
public class SuperBeaconMenu extends AbstractContainerMenu {
   private static final int DATA_COUNT = 9;
   private static final int EFFECT_BUTTON_START = 2;
   private static final int CLEAR_EFFECT_BUTTON = 30;
   private static final int TOGGLE_WORKING_AREA_BUTTON = 31;

   private final AbstractSuperBeaconBlockEntity beacon;
   private final ContainerData data;
   private final Consumer<ServerPlayer> powerUp;

   public SuperBeaconMenu(int id, Inventory inventory) {
      this(id, inventory, null, null, new SimpleContainerData(DATA_COUNT),
         WitherStormModMenuTypes.SUPER_BEACON.get());
   }

   public SuperBeaconMenu(int id, Inventory inventory, AbstractSuperBeaconBlockEntity beacon) {
      this(id, inventory, beacon, beacon == null ? null : beacon::doPowerUp,
         createData(beacon), WitherStormModMenuTypes.SUPER_BEACON.get());
   }

   protected SuperBeaconMenu(int id, Inventory inventory, AbstractSuperBeaconBlockEntity beacon,
         net.minecraft.world.inventory.MenuType<?> menuType) {
      this(id, inventory, beacon, beacon == null ? null : beacon::doPowerUp, createData(beacon), menuType);
   }

   private SuperBeaconMenu(int id, Inventory inventory, AbstractSuperBeaconBlockEntity beacon,
         Consumer<ServerPlayer> powerUp, ContainerData data, net.minecraft.world.inventory.MenuType<?> menuType) {
      super(menuType, id);
      this.beacon = beacon;
      this.powerUp = powerUp;
      this.data = data;
      this.addDataSlots(data);
   }

   /** The original menu receives the block entity callback and owns its invocation. */
   public void doPowerUp(ServerPlayer player) {
      if (this.powerUp != null) {
         this.powerUp.accept(player);
      }
   }

   private static ContainerData createData(AbstractSuperBeaconBlockEntity beacon) {
      if (beacon == null) {
         return new SimpleContainerData(DATA_COUNT);
      }
      return new ContainerData() {
         @Override
         public void set(int index, int value) {
            // Beacon state is authoritative on the server.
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
               case 6 -> beacon.showWorkingArea() ? 1 : 0;
               case 7 -> beacon instanceof SuperSupportBeaconBlockEntity ? 1 : 0;
               case 8 -> beacon.getEffectSetCooldown();
               default -> 0;
            };
         }

         @Override
         public int getCount() {
            return DATA_COUNT;
         }
      };
   }

   @Override
   public ItemStack quickMoveStack(Player player, int index) {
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
      if (buttonId == CLEAR_EFFECT_BUTTON) {
         this.beacon.setEffect(null);
         if (player instanceof ServerPlayer serverPlayer) {
            this.doPowerUp(serverPlayer);
         }
         return true;
      }
      if (buttonId == TOGGLE_WORKING_AREA_BUTTON) {
         this.beacon.setShowWorkingArea(!this.beacon.showWorkingArea());
         return true;
      }

      int effectIndex = buttonId - EFFECT_BUTTON_START;
      List<Holder<MobEffect>> effects = this.beacon.getValidEffects();
      if (effectIndex >= 0 && effectIndex < effects.size()
            && this.beacon.getEffectSetCooldown() <= 0) {
         this.beacon.setEffect(effects.get(effectIndex));
         this.beacon.setEffectSetCooldown(200);
         if (player instanceof ServerPlayer serverPlayer) {
            this.doPowerUp(serverPlayer);
         }
         return true;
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

   /**
    * The server passes the available list through the block entity. The client
    * reconstructs the same fixed vanilla list from the synchronized beacon
    * kind and support colour, avoiding a second custom networking channel.
    */
   public List<Holder<MobEffect>> getValidEffects() {
      if (this.beacon != null) {
         return this.beacon.getValidEffects();
      }
      if (!this.isSupportBeacon()) {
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
      return switch (this.getSupportColorId()) {
         case 0 -> List.of(MobEffects.NIGHT_VISION, MobEffects.WATER_BREATHING, MobEffects.DIG_SPEED);
         case 1 -> List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DOLPHINS_GRACE, MobEffects.JUMP);
         case 2 -> List.of(MobEffects.DAMAGE_BOOST, MobEffects.INVISIBILITY, MobEffects.FIRE_RESISTANCE);
         case 3 -> List.of(MobEffects.DAMAGE_RESISTANCE, MobEffects.REGENERATION, MobEffects.SATURATION);
         default -> List.of();
      };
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

   public int getEffectSetCooldown() {
      return this.data.get(8);
   }

   public int getSupportColorId() {
      return this.data.get(3);
   }

   public boolean isSupportBeacon() {
      return this.data.get(7) != 0;
   }

   public boolean isShowingWorkingArea() {
      return this.data.get(6) != 0;
   }

   public int getSelectedEffectIndex() {
      int selectedId = this.getSelectedEffectId();
      if (selectedId < 0) {
         return -1;
      }
      List<Holder<MobEffect>> effects = this.getValidEffects();
      for (int i = 0; i < effects.size(); i++) {
         if (BuiltInRegistries.MOB_EFFECT.getId(effects.get(i).value()) == selectedId) {
            return i;
         }
      }
      return -1;
   }

   public Component getEffectName(Holder<MobEffect> holder) {
      ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(holder.value());
      return key == null ? Component.empty()
         : Component.translatable("effect." + key.getNamespace() + "." + key.getPath());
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
