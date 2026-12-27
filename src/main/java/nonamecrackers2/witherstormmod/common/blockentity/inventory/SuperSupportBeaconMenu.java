package nonamecrackers2.witherstormmod.common.blockentity.inventory;

import net.minecraft.world.entity.player.Inventory;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;

/** Separate menu identity for support beacons, matching the original registry. */
public final class SuperSupportBeaconMenu extends SuperBeaconMenu {
   public SuperSupportBeaconMenu(int id, Inventory inventory) {
      super(id, inventory, null, WitherStormModMenuTypes.SUPER_SUPPORT_BEACON.get());
   }

   public SuperSupportBeaconMenu(int id, Inventory inventory, SuperSupportBeaconBlockEntity beacon) {
      super(id, inventory, beacon, WitherStormModMenuTypes.SUPER_SUPPORT_BEACON.get());
   }
}
