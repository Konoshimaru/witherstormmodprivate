package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedCow;
import nonamecrackers2.witherstormmod.common.entity.SickenedPig;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;
import nonamecrackers2.witherstormmod.common.entity.SuperTNTEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;

public class WitherStormModEntityTypes {
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "witherstormmod");
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedZombie>> SICKENED_ZOMBIE = ENTITIES.register("sickened_zombie",
      () -> EntityType.Builder.<SickenedZombie>of(SickenedZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8).build("sickened_zombie"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedSkeleton>> SICKENED_SKELETON = ENTITIES.register("sickened_skeleton",
      () -> EntityType.Builder.<SickenedSkeleton>of(SickenedSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).clientTrackingRange(8).build("sickened_skeleton"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedSpider>> SICKENED_SPIDER = ENTITIES.register("sickened_spider",
      () -> EntityType.Builder.<SickenedSpider>of(SickenedSpider::new, MobCategory.MONSTER).sized(1.6F, 1.1F).clientTrackingRange(8).build("sickened_spider"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedCreeper>> SICKENED_CREEPER = ENTITIES.register("sickened_creeper",
      () -> EntityType.Builder.<SickenedCreeper>of(SickenedCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8).build("sickened_creeper"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedCow>> SICKENED_COW = ENTITIES.register("sickened_cow",
      () -> EntityType.Builder.<SickenedCow>of(SickenedCow::new, MobCategory.MONSTER).sized(0.9F, 1.4F).clientTrackingRange(10).build("sickened_cow"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedPig>> SICKENED_PIG = ENTITIES.register("sickened_pig",
      () -> EntityType.Builder.<SickenedPig>of(SickenedPig::new, MobCategory.MONSTER).sized(0.9F, 0.9F).clientTrackingRange(10).build("sickened_pig"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedChicken>> SICKENED_CHICKEN = ENTITIES.register("sickened_chicken",
      () -> EntityType.Builder.<SickenedChicken>of(SickenedChicken::new, MobCategory.MONSTER).sized(0.4F, 0.7F).clientTrackingRange(10).build("sickened_chicken"));
   public static final DeferredHolder<EntityType<?>, EntityType<WitherStormEntity>> WITHER_STORM = ENTITIES.register("wither_storm",
      () -> EntityType.Builder.<WitherStormEntity>of(WitherStormEntity::new, MobCategory.MONSTER).sized(0.9F, 3.5F).fireImmune().clientTrackingRange(10).build("wither_storm"));
   public static final DeferredHolder<EntityType<?>, EntityType<BlockClusterEntity>> BLOCK_CLUSTER = ENTITIES.register("block_cluster",
      () -> EntityType.Builder.<BlockClusterEntity>of(BlockClusterEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).fireImmune().noSummon()
         .clientTrackingRange(12).updateInterval(2).build("block_cluster"));
   public static final DeferredHolder<EntityType<?>, EntityType<SuperTNTEntity>> SUPER_TNT = ENTITIES.register("super_tnt",
      () -> EntityType.Builder.<SuperTNTEntity>of(SuperTNTEntity::new, MobCategory.MISC).fireImmune().sized(0.98F, 0.98F)
         .clientTrackingRange(10).updateInterval(10).build("super_tnt"));
}
