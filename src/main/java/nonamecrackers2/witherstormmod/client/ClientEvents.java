package nonamecrackers2.witherstormmod.client;

import nonamecrackers2.witherstormmod.client.SickenedVillagerRenderer;
import nonamecrackers2.witherstormmod.client.model.SickenedVillagerModel;
import nonamecrackers2.witherstormmod.client.SickenedPhantomRenderer;
import nonamecrackers2.witherstormmod.client.SickenedParrotRenderer;
import nonamecrackers2.witherstormmod.client.SickenedWolfRenderer;
import nonamecrackers2.witherstormmod.client.SickenedCatRenderer;
import nonamecrackers2.witherstormmod.client.SickenedMushroomCowRenderer;
import nonamecrackers2.witherstormmod.client.SickenedBeeRenderer;
import nonamecrackers2.witherstormmod.client.SickenedPillagerRenderer;
import nonamecrackers2.witherstormmod.client.SickenedVindicatorRenderer;
import nonamecrackers2.witherstormmod.client.SickenedIronGolemRenderer;
import nonamecrackers2.witherstormmod.client.SickenedSnowGolemRenderer;
import nonamecrackers2.witherstormmod.client.WitheredSymbiontRenderer;
import nonamecrackers2.witherstormmod.client.BowelsFogColorManager;

import java.util.Map;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import nonamecrackers2.witherstormmod.client.gui.menu.WitheredPhlegmScreen;
import nonamecrackers2.witherstormmod.client.gui.menu.SuperBeaconScreen;
import nonamecrackers2.witherstormmod.client.particle.PhlegmBlockParticle;
import nonamecrackers2.witherstormmod.client.particle.CommandBlockParticle;
import nonamecrackers2.witherstormmod.client.particle.TractorBeamParticle;
import nonamecrackers2.witherstormmod.common.init.WitherStormModMenuTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModParticleTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormCommandBlockModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback1_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback1_2Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormGrowingHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback2_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormPregnantHunchbackModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback3_1Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormHunchback3_2Model;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateEvolvedDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormEvolvedDestroyerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormIntermediateEvolvedDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormEvolvedDevourerModel;
import nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormDismantledModel;

@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
   public static final ModelLayerLocation SICKENED_VILLAGER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "sickened_villager"), "main");
   public static final ModelLayerLocation SICKENED_VILLAGER_INNER_ARMOR = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "sickened_villager_inner_armor"), "main");
   public static final ModelLayerLocation SICKENED_VILLAGER_OUTER_ARMOR = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "sickened_villager_outer_armor"), "main");
   public static final ModelLayerLocation SICKENED_IRON_GOLEM = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "sickened_iron_golem"), "main");
   public static final ModelLayerLocation SYMBIONT_INNER_ARMOR = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "withered_symbiont"), "inner_armor");
   public static final ModelLayerLocation SYMBIONT_OUTER_ARMOR = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("witherstormmod", "withered_symbiont"), "outer_armor");
   public static final ModelLayerLocation WITHERED_SYMBIONT = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "withered_symbiont"), "main");
   public static final ModelLayerLocation FLAMING_SKULL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "flaming_wither_skull"), "main");
   public static final ModelLayerLocation P0 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase0");
   public static final ModelLayerLocation P1 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase1");
   public static final ModelLayerLocation P1_1 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase1_1");
   public static final ModelLayerLocation P1_2 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase1_2");
   public static final ModelLayerLocation P2 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase2");
   public static final ModelLayerLocation P2_1 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase2_1");
   public static final ModelLayerLocation P3 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase3");
   public static final ModelLayerLocation P3_1 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase3_1");
   public static final ModelLayerLocation P3_2 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase3_2");

   public static final ModelLayerLocation P4 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase4");
   public static final ModelLayerLocation P4_5 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase4_5");
   public static final ModelLayerLocation P5 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase5");
   public static final ModelLayerLocation P5_5 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase5_5");
   public static final ModelLayerLocation P6 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase6");
   public static final ModelLayerLocation P6_5 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase6_5");
   public static final ModelLayerLocation P7 = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "phase7");
   public static final ModelLayerLocation PD = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "dismantled");
   public static final ModelLayerLocation SEGMENT = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "segment");
   public static final ModelLayerLocation TORN = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("witherstormmod", "wither_storm"), "torn");

   @SubscribeEvent
   public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
      event.register(ResourceLocation.fromNamespaceAndPath("witherstormmod", "bowels"),
         new BowelsDimensionEffects());
   }

   @SubscribeEvent
   public static void registerResourceReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(BowelsFogColorManager.INSTANCE);
   }

   @SubscribeEvent
   public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet(WitherStormModParticleTypes.PHLEGM.get(), PhlegmBlockParticle.Provider::new);
      event.registerSpriteSet(WitherStormModParticleTypes.COMMAND_BLOCK.get(), CommandBlockParticle.Provider::new);
      event.registerSpriteSet(WitherStormModParticleTypes.TRACTOR_BEAM.get(), TractorBeamParticle.Provider::new);
   }

   private static int taintedDustColor(BlockState state) {
      int power = 0;
      for (Map.Entry<Property<?>, Comparable<?>> entry : state.getValues().entrySet()) {
         if ("power".equals(entry.getKey().getName()) && entry.getValue() instanceof Integer value) {
            power = value;
            break;
         }
      }
      return RedStoneWireBlock.getColorForPower(power);
   }

   @SubscribeEvent
   public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
      event.register((state, level, pos, tintIndex) -> taintedDustColor(state),
         WitherStormModBlocks.TAINTED_DUST.get());
   }

   @SubscribeEvent
   public static void setupClient(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         Sheets.addWoodType(WitherStormModBlocks.TAINTED);
         BlockEntityRenderers.register(WitherStormModBlockEntityTypes.TAINTED_SIGN.get(), SignRenderer::new);
         BlockEntityRenderers.register(WitherStormModBlockEntityTypes.TAINTED_HANGING_SIGN.get(), HangingSignRenderer::new);
         BlockEntityRenderers.register(WitherStormModBlockEntityTypes.SUPER_BEACON.get(), SuperBeaconRenderer::new);
         BlockEntityRenderers.register(WitherStormModBlockEntityTypes.SUPER_SUPPORT_BEACON.get(), SuperSupportBeaconRenderer::new);
         BlockEntityRenderers.register(WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), WitheredPhlegmRenderer::new);
      });
   }

   @SubscribeEvent
   public static void registerMenuScreens(RegisterMenuScreensEvent event) {
      event.register(WitherStormModMenuTypes.WITHERED_PHLEGM.get(), WitheredPhlegmScreen::new);
      event.register(WitherStormModMenuTypes.SUPER_BEACON.get(), SuperBeaconScreen::new);
      event.register(WitherStormModMenuTypes.SUPER_SUPPORT_BEACON.get(), SuperBeaconScreen::new);
   }

   @SubscribeEvent
   public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(SICKENED_VILLAGER, SickenedVillagerModel::createBodyLayer);
      event.registerLayerDefinition(SICKENED_VILLAGER_INNER_ARMOR, () -> SickenedVillagerModel.createArmorLayer(new CubeDeformation(0.5F)));
      event.registerLayerDefinition(SICKENED_VILLAGER_OUTER_ARMOR, () -> SickenedVillagerModel.createArmorLayer(new CubeDeformation(1.0F)));
      event.registerLayerDefinition(SICKENED_IRON_GOLEM, nonamecrackers2.witherstormmod.client.model.SickenedIronGolemModel::createBodyLayer);
       event.registerLayerDefinition(WITHERED_SYMBIONT, nonamecrackers2.witherstormmod.client.model.WitheredSymbiontModel::createLayerDefinition);
      event.registerLayerDefinition(SYMBIONT_INNER_ARMOR, () -> net.minecraft.client.model.geom.builders.LayerDefinition.create(
         net.minecraft.client.model.HumanoidModel.createMesh(new CubeDeformation(0.5F), 0.0F), 64, 32));
      event.registerLayerDefinition(SYMBIONT_OUTER_ARMOR, () -> net.minecraft.client.model.geom.builders.LayerDefinition.create(
         net.minecraft.client.model.HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F), 64, 32));
      event.registerLayerDefinition(P0, () -> WitherStormCommandBlockModel.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P1, () -> WitherStormHunchbackModel.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P1_1, () -> WitherStormHunchback1_1Model.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P1_2, () -> WitherStormHunchback1_2Model.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P2, () -> WitherStormGrowingHunchbackModel.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P2_1, () -> WitherStormHunchback2_1Model.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P3, () -> WitherStormPregnantHunchbackModel.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P3_1, () -> WitherStormHunchback3_1Model.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P3_2, () -> WitherStormHunchback3_2Model.createLayerDefinition(CubeDeformation.NONE));
      event.registerLayerDefinition(P4, WitherStormDestroyerModel::createLayerDefinition);
      event.registerLayerDefinition(P4_5, WitherStormIntermediateEvolvedDestroyerModel::createLayerDefinition);
      event.registerLayerDefinition(P5, WitherStormEvolvedDestroyerModel::createLayerDefinition);
      event.registerLayerDefinition(P5_5, WitherStormIntermediateDevourerModel::createLayerDefinition);
      event.registerLayerDefinition(P6, WitherStormDevourerModel::createLayerDefinition);
      event.registerLayerDefinition(P6_5, WitherStormIntermediateEvolvedDevourerModel::createLayerDefinition);
      event.registerLayerDefinition(P7, WitherStormEvolvedDevourerModel::createLayerDefinition);
      event.registerLayerDefinition(PD, WitherStormDismantledModel::createLayerDefinition);
      event.registerLayerDefinition(SEGMENT, nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormSegmentModel::createLayerDefinition);
      event.registerLayerDefinition(TORN, nonamecrackers2.witherstormmod.client.renderer.entity.model.witherstorm.impl.WitherStormTornEvolvedDevourerModel::createLayerDefinition);
      event.registerLayerDefinition(FLAMING_SKULL, FlamingWitherSkullRenderer::createLayerDefinition);
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void registerVanillaRenderer(EntityRenderersEvent.RegisterRenderers event, EntityType type, EntityRendererProvider renderer) {
      // The vanilla species renderer accepts the vanilla parent class; each Sickened type
      // extends that class, so the parent renderer/model is valid for this subtype.
      event.registerEntityRenderer(type, renderer);
   }

   @SubscribeEvent
   public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), SickenedZombieRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_SKELETON.get(), SickenedSkeletonRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_SPIDER.get(), SickenedSpiderRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_CREEPER.get(), SickenedCreeperRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_COW.get(), SickenedCowRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_PIG.get(), SickenedPigRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), SickenedChickenRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_VILLAGER.get(), SickenedVillagerRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_PHANTOM.get(), SickenedPhantomRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_PARROT.get(), SickenedParrotRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_WOLF.get(), SickenedWolfRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_CAT.get(), SickenedCatRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), SickenedMushroomCowRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_BEE.get(), SickenedBeeRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_PILLAGER.get(), SickenedPillagerRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), SickenedVindicatorRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get(), SickenedIronGolemRenderer::new);
      registerVanillaRenderer(event, WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), SickenedSnowGolemRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.WITHERED_SYMBIONT.get(), WitheredSymbiontRenderer::new);
       event.registerEntityRenderer(WitherStormModEntityTypes.WITHER_STORM.get(), WitherStormRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get(), WitherStormRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.COMMAND_BLOCK.get(), CommandBlockRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.TENTACLE.get(), CommandTentacleRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.WITHER_STORM_HEAD.get(), SeveredHeadRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.TENTACLE_SPIKE.get(), TentacleSpikeRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.BLOCK_CLUSTER.get(), BlockClusterRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.SUPER_TNT.get(), net.minecraft.client.renderer.entity.TntRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.FLAMING_WITHER_SKULL.get(), FlamingWitherSkullRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.BLUE_FLAMING_WITHER_SKULL.get(), FlamingWitherSkullRenderer::new);
      event.registerEntityRenderer(WitherStormModEntityTypes.FORMIDIBOMB.get(), nonamecrackers2.witherstormmod.client.FormidibombRenderer::new);
   }
}
