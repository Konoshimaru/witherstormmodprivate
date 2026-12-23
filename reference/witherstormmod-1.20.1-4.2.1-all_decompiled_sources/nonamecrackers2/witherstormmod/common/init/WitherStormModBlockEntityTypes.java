/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.blockentity.FireworkBundleBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;

public class WitherStormModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = (DeferredRegister<BlockEntityType<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "witherstormmod");
    public static final RegistryObject<BlockEntityType<FormidibombBlockEntity>> FORMIDIBOMB = BLOCK_ENTITIES.register("formidibomb", WitherStormModBlockEntityTypes::lambda$static$0);
    public static final RegistryObject<BlockEntityType<SuperBeaconBlockEntity>> SUPER_BEACON = BLOCK_ENTITIES.register("super_beacon", WitherStormModBlockEntityTypes::lambda$static$1);
    public static final RegistryObject<BlockEntityType<SuperSupportBeaconBlockEntity>> SUPER_SUPPORT_BEACON = BLOCK_ENTITIES.register("super_support_beacon", WitherStormModBlockEntityTypes::lambda$static$2);
    public static final RegistryObject<BlockEntityType<FireworkBundleBlockEntity>> FIREWORK_BUNDLE = BLOCK_ENTITIES.register("firework_bundle", WitherStormModBlockEntityTypes::lambda$static$3);
    public static final RegistryObject<BlockEntityType<WitheredPhlegmBlockEntity>> WITHERED_PHLEGM = BLOCK_ENTITIES.register("withered_phlegm", WitherStormModBlockEntityTypes::lambda$static$4);
}
