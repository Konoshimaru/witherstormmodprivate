package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredBeaconMenu;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredSupportBeaconMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.SimpleContainer;
import java.util.function.Supplier;

public final class WitherStormModMenuTypes {
    public static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.MENU, WitherStormMod.MODID);
    public static final Supplier<MenuType<WitheredPhlegmMenu>> WITHERED_PHLEGM =
        TYPES.register("withered_phlegm", () -> IForgeMenuType.create((id, inventory, data) -> new WitheredPhlegmMenu(id, inventory)));
    public static final Supplier<MenuType<WitheredBeaconMenu>> SUPER_BEACON =
        TYPES.register("super_beacon", () -> IForgeMenuType.create((id, inventory, data) -> {
            net.minecraft.core.BlockPos pos = data.readBlockPos();
            BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
            if (blockEntity instanceof nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity beacon) {
                return new WitheredBeaconMenu(id, inventory, beacon, beacon.getMenuData());
            }
            return new WitheredBeaconMenu(id, inventory, new SimpleContainer(16), new net.minecraft.world.inventory.SimpleContainerData(3));
        }));
    public static final Supplier<MenuType<WitheredSupportBeaconMenu>> SUPER_SUPPORT_BEACON =
        TYPES.register("super_support_beacon", () -> IForgeMenuType.create((id, inventory, data) -> {
            net.minecraft.core.BlockPos pos = data.readBlockPos();
            BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
            if (blockEntity instanceof nonamecrackers2.witherstormmod.common.blockentity.WitheredSupportBeaconBlockEntity beacon)
                return new WitheredSupportBeaconMenu(id, inventory, beacon, beacon.getMenuData());
            return new WitheredSupportBeaconMenu(id, inventory);
        }));
    private WitherStormModMenuTypes() {}
}