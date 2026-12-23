package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;

public final class WitherStormModMenuTypes {
   public static final DeferredRegister<MenuType<?>> MENU_TYPES =
      DeferredRegister.create(Registries.MENU, "witherstormmod");

   public static final DeferredHolder<MenuType<?>, MenuType<WitheredPhlegmMenu>> WITHERED_PHLEGM =
      MENU_TYPES.register("withered_phlegm",
         () -> new MenuType<>(WitheredPhlegmMenu::new, FeatureFlags.DEFAULT_FLAGS));

   public static final DeferredHolder<MenuType<?>, MenuType<SuperBeaconMenu>> SUPER_BEACON =
      MENU_TYPES.register("super_beacon",
         () -> new MenuType<>(SuperBeaconMenu::new, FeatureFlags.DEFAULT_FLAGS));

   private WitherStormModMenuTypes() {
   }
}
