package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.blockentity.WitheredPhlegmBlockEntity;

public final class WitherStormModBlockEntityTypes {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "witherstormmod");

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WitheredPhlegmBlockEntity>> WITHERED_PHLEGM =
      BLOCK_ENTITIES.register("withered_phlegm",
         () -> BlockEntityType.Builder.of(WitheredPhlegmBlockEntity::new,
            WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get()).build(null));

   private WitherStormModBlockEntityTypes() {
   }
}
