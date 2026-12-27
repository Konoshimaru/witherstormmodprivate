/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperBeaconMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.SuperSupportBeaconMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;

public class WitherStormModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = (DeferredRegister<MenuType<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.MENU_TYPES, "witherstormmod");
    public static final RegistryObject<MenuType<SuperBeaconMenu>> SUPER_BEACON = MENU_TYPES.register("super_beacon", WitherStormModMenuTypes::lambda$static$0);
    public static final RegistryObject<MenuType<SuperSupportBeaconMenu>> SUPER_SUPPORT_BEACON = MENU_TYPES.register("super_support_beacon", WitherStormModMenuTypes::lambda$static$1);
    public static final RegistryObject<MenuType<WitheredPhlegmMenu>> WITHERED_PHLEGM = MENU_TYPES.register("withered_phlegm", WitherStormModMenuTypes::lambda$static$2);
}
