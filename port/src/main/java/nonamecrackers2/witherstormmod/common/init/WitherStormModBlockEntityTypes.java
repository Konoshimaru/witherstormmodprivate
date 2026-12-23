package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredBeaconBlockEntity;

import java.util.function.Supplier;

public final class WitherStormModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, WitherStormMod.MODID);
    public static final Supplier<BlockEntityType<WitheredPhlegmBlockEntity>> WITHERED_PHLEGM =
        TYPES.register("withered_phlegm", () -> BlockEntityType.Builder.of(WitheredPhlegmBlockEntity::new,
            WitherStormModOrganicBlocks.WITHERED_PHLEGM_BLOCK.get()).build(null));
    public static final Supplier<BlockEntityType<WitheredBeaconBlockEntity>> WITHERED_BEACON =
        TYPES.register("withered_beacon", () -> BlockEntityType.Builder.of(WitheredBeaconBlockEntity::new,
            WitherStormModBeaconBlocks.WITHERED_BEACON.get()).build(null));
    private WitherStormModBlockEntityTypes() {}
}