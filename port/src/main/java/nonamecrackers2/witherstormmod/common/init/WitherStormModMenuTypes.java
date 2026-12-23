package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IForgeMenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import java.util.function.Supplier;

public final class WitherStormModMenuTypes {
    public static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.MENU, WitherStormMod.MODID);
    public static final Supplier<MenuType<WitheredPhlegmMenu>> WITHERED_PHLEGM =
        TYPES.register("withered_phlegm", () -> IForgeMenuType.create((id, inventory, data) -> new WitheredPhlegmMenu(id, inventory)));
    private WitherStormModMenuTypes() {}
}