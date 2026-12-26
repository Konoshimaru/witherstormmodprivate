package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem;
import nonamecrackers2.witherstormmod.common.entity.SickenedVindicator;
import nonamecrackers2.witherstormmod.common.entity.SickenedPillager;
import nonamecrackers2.witherstormmod.common.entity.SickenedBee;
import nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow;
import nonamecrackers2.witherstormmod.common.entity.SickenedCat;
import nonamecrackers2.witherstormmod.common.entity.SickenedWolf;
import nonamecrackers2.witherstormmod.common.entity.SickenedParrot;
import nonamecrackers2.witherstormmod.common.entity.SickenedPhantom;
import nonamecrackers2.witherstormmod.common.entity.SickenedVillager;
import nonamecrackers2.witherstormmod.common.entity.SickenedCow;
import nonamecrackers2.witherstormmod.common.entity.SickenedPig;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;
import nonamecrackers2.witherstormmod.common.entity.FlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity;
import nonamecrackers2.witherstormmod.common.entity.BlueFlamingWitherSkullEntity;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;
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
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedVillager>> SICKENED_VILLAGER = ENTITIES.register("sickened_villager",
      () -> EntityType.Builder.<SickenedVillager>of(SickenedVillager::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(10).build("sickened_villager"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedPhantom>> SICKENED_PHANTOM = ENTITIES.register("sickened_phantom",
      () -> EntityType.Builder.<SickenedPhantom>of(SickenedPhantom::new, MobCategory.MONSTER).sized(0.9F, 0.5F).clientTrackingRange(10).build("sickened_phantom"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedParrot>> SICKENED_PARROT = ENTITIES.register("sickened_parrot",
      () -> EntityType.Builder.<SickenedParrot>of(SickenedParrot::new, MobCategory.MONSTER).sized(0.5F, 0.9F).clientTrackingRange(10).build("sickened_parrot"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedWolf>> SICKENED_WOLF = ENTITIES.register("sickened_wolf",
      () -> EntityType.Builder.<SickenedWolf>of(SickenedWolf::new, MobCategory.MONSTER).sized(0.6F, 0.85F).clientTrackingRange(10).build("sickened_wolf"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedCat>> SICKENED_CAT = ENTITIES.register("sickened_cat",
      () -> EntityType.Builder.<SickenedCat>of(SickenedCat::new, MobCategory.MONSTER).sized(0.6F, 0.7F).clientTrackingRange(10).build("sickened_cat"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedMushroomCow>> SICKENED_MUSHROOM_COW = ENTITIES.register("sickened_mushroom_cow",
      () -> EntityType.Builder.<SickenedMushroomCow>of(SickenedMushroomCow::new, MobCategory.MONSTER).sized(0.9F, 1.4F).clientTrackingRange(10).build("sickened_mushroom_cow"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedBee>> SICKENED_BEE = ENTITIES.register("sickened_bee",
      () -> EntityType.Builder.<SickenedBee>of(SickenedBee::new, MobCategory.MONSTER).sized(0.7F, 0.6F).clientTrackingRange(10).build("sickened_bee"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedPillager>> SICKENED_PILLAGER = ENTITIES.register("sickened_pillager",
      () -> EntityType.Builder.<SickenedPillager>of(SickenedPillager::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(10).build("sickened_pillager"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedVindicator>> SICKENED_VINDICATOR = ENTITIES.register("sickened_vindicator",
      () -> EntityType.Builder.<SickenedVindicator>of(SickenedVindicator::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(10).build("sickened_vindicator"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedIronGolem>> SICKENED_IRON_GOLEM = ENTITIES.register("sickened_iron_golem",
      () -> EntityType.Builder.<SickenedIronGolem>of(SickenedIronGolem::new, MobCategory.MONSTER).sized(1.4F, 2.7F).clientTrackingRange(10).build("sickened_iron_golem"));
   public static final DeferredHolder<EntityType<?>, EntityType<SickenedSnowGolem>> SICKENED_SNOW_GOLEM = ENTITIES.register("sickened_snow_golem",
      () -> EntityType.Builder.<SickenedSnowGolem>of(SickenedSnowGolem::new, MobCategory.MONSTER).sized(0.7F, 1.9F).clientTrackingRange(10).build("sickened_snow_golem"));
   public static final DeferredHolder<EntityType<?>, EntityType<WitheredSymbiontEntity>> WITHERED_SYMBIONT = ENTITIES.register("withered_symbiont",
      () -> EntityType.Builder.<WitheredSymbiontEntity>of(WitheredSymbiontEntity::new, MobCategory.MONSTER).fireImmune().sized(1.2F, 3.8F).clientTrackingRange(10).build("withered_symbiont"));
   public static final DeferredHolder<EntityType<?>, EntityType<WitherStormEntity>> WITHER_STORM = ENTITIES.register("wither_storm",
      () -> EntityType.Builder.<WitherStormEntity>of(WitherStormEntity::new, MobCategory.MONSTER).sized(0.9F, 3.5F).fireImmune().clientTrackingRange(10).build("wither_storm"));
   public static final DeferredHolder<EntityType<?>, EntityType<WitherStormSegmentEntity>> WITHER_STORM_SEGMENT = ENTITIES.register("wither_storm_segment",
      () -> EntityType.Builder.<WitherStormSegmentEntity>of(WitherStormSegmentEntity::new, MobCategory.MONSTER).sized(0.9F, 3.5F).fireImmune().clientTrackingRange(10).build("wither_storm_segment"));
   public static final DeferredHolder<EntityType<?>, EntityType<nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity>> COMMAND_BLOCK = ENTITIES.register("command_block",
      () -> EntityType.Builder.<nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity>of(nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity::new, MobCategory.MISC)
         .sized(1.0F, 1.0F).fireImmune().clientTrackingRange(10).build("command_block"));
   public static final DeferredHolder<EntityType<?>, EntityType<nonamecrackers2.witherstormmod.common.entity.TentacleEntity>> TENTACLE = ENTITIES.register("tentacle",
      () -> EntityType.Builder.<nonamecrackers2.witherstormmod.common.entity.TentacleEntity>of(nonamecrackers2.witherstormmod.common.entity.TentacleEntity::new, MobCategory.MISC)
         .sized(2.0F, 4.0F).fireImmune().clientTrackingRange(10).build("tentacle"));
   public static final DeferredHolder<EntityType<?>, EntityType<nonamecrackers2.witherstormmod.common.entity.TentacleSpike>> TENTACLE_SPIKE = ENTITIES.register("tentacle_spike",
      () -> EntityType.Builder.<nonamecrackers2.witherstormmod.common.entity.TentacleSpike>of(nonamecrackers2.witherstormmod.common.entity.TentacleSpike::new, MobCategory.MISC)
         .sized(0.5F, 1.4F).clientTrackingRange(6).updateInterval(2).build("tentacle_spike"));
   public static final DeferredHolder<EntityType<?>, EntityType<nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity>> WITHER_STORM_HEAD = ENTITIES.register("wither_storm_head",
      () -> EntityType.Builder.<nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity>of(nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity::new, MobCategory.MONSTER)
         .sized(5.0F, 5.0F).fireImmune().clientTrackingRange(10).build("wither_storm_head"));
   public static final DeferredHolder<EntityType<?>, EntityType<BlockClusterEntity>> BLOCK_CLUSTER = ENTITIES.register("block_cluster",
      () -> EntityType.Builder.<BlockClusterEntity>of(BlockClusterEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).fireImmune().noSummon()
         .clientTrackingRange(12).updateInterval(2).build("block_cluster"));
   public static final DeferredHolder<EntityType<?>, EntityType<SuperTNTEntity>> SUPER_TNT = ENTITIES.register("super_tnt",
      () -> EntityType.Builder.<SuperTNTEntity>of(SuperTNTEntity::new, MobCategory.MISC).fireImmune().sized(0.98F, 0.98F)
         .clientTrackingRange(10).updateInterval(10).build("super_tnt"));
   public static final DeferredHolder<EntityType<?>, EntityType<FlamingWitherSkullEntity>> FLAMING_WITHER_SKULL = ENTITIES.register("flaming_wither_skull",
      () -> EntityType.Builder.<FlamingWitherSkullEntity>of(FlamingWitherSkullEntity::new, MobCategory.MISC).sized(0.8F, 0.8F)
         .clientTrackingRange(4).updateInterval(10).build("flaming_wither_skull"));
   public static final DeferredHolder<EntityType<?>, EntityType<BlueFlamingWitherSkullEntity>> BLUE_FLAMING_WITHER_SKULL = ENTITIES.register("blue_flaming_wither_skull",
      () -> EntityType.Builder.<BlueFlamingWitherSkullEntity>of(BlueFlamingWitherSkullEntity::new, MobCategory.MISC).sized(0.8F, 0.8F)
         .clientTrackingRange(4).updateInterval(10).build("blue_flaming_wither_skull"));
   public static final DeferredHolder<EntityType<?>, EntityType<FormidibombEntity>> FORMIDIBOMB = ENTITIES.register("formidibomb",
      () -> EntityType.Builder.<FormidibombEntity>of(FormidibombEntity::new, MobCategory.MISC).fireImmune().sized(0.98F, 0.98F)
         .clientTrackingRange(10).build("formidibomb"));
}
