package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.SuperSupportBeaconBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.TaintedSignBlockEntity;
import nonamecrackers2.witherstormmod.common.blockentity.TaintedHangingSignBlockEntity;

public final class WitherStormModBlockEntityTypes {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "witherstormmod");

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity>> FORMIDIBOMB =
      BLOCK_ENTITIES.register("formidibomb",
         () -> BlockEntityType.Builder.of(nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity::new,
            WitherStormModBlocks.FORMIDIBOMB.get()).build(null));

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WitheredPhlegmBlockEntity>> WITHERED_PHLEGM =
      BLOCK_ENTITIES.register("withered_phlegm",
         () -> BlockEntityType.Builder.of(WitheredPhlegmBlockEntity::new,
            WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get()).build(null));

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SuperBeaconBlockEntity>> SUPER_BEACON =
      BLOCK_ENTITIES.register("super_beacon",
         () -> BlockEntityType.Builder.of(SuperBeaconBlockEntity::new,
            WitherStormModBlocks.SUPER_BEACON.get()).build(null));

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SuperSupportBeaconBlockEntity>> SUPER_SUPPORT_BEACON =
      BLOCK_ENTITIES.register("super_support_beacon",
         () -> BlockEntityType.Builder.of(SuperSupportBeaconBlockEntity::new,
            WitherStormModBlocks.SUPER_SUPPORT_BEACON.get()).build(null));

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TaintedSignBlockEntity>> TAINTED_SIGN =
      BLOCK_ENTITIES.register("tainted_sign",
         () -> BlockEntityType.Builder.of(TaintedSignBlockEntity::new,
            WitherStormModBlocks.TAINTED_SIGN.get(), WitherStormModBlocks.TAINTED_WALL_SIGN.get()).build(null));

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TaintedHangingSignBlockEntity>> TAINTED_HANGING_SIGN =
      BLOCK_ENTITIES.register("tainted_hanging_sign",
         () -> BlockEntityType.Builder.of(TaintedHangingSignBlockEntity::new,
            WitherStormModBlocks.TAINTED_HANGING_SIGN.get(), WitherStormModBlocks.TAINTED_WALL_HANGING_SIGN.get()).build(null));

   private WitherStormModBlockEntityTypes() {
   }
}
