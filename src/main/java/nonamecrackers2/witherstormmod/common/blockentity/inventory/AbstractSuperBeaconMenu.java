package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * Shared slotless control-menu base for the Withered Beacon variants.
 * Container data is synchronized by AbstractContainerMenu; actions remain
 * server-authoritative in the concrete beacon menu.
 */
public abstract class AbstractSuperBeaconMenu extends AbstractContainerMenu {
   protected final ContainerData data;
   private final Consumer<ServerPlayer> powerUp;

   protected AbstractSuperBeaconMenu(MenuType<?> menuType, int id, ContainerData data,
         Consumer<ServerPlayer> powerUp) {
      super(menuType, id);
      this.data = data;
      this.powerUp = powerUp;
      this.addDataSlots(data);
   }

   public void doPowerUp(ServerPlayer player) {
      if (this.powerUp != null) {
         this.powerUp.accept(player);
      }
   }

   @Override
   public ItemStack quickMoveStack(Player player, int slot) {
      return ItemStack.EMPTY;
   }
}
