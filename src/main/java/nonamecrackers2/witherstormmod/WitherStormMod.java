package nonamecrackers2.witherstormmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemCraftingReloadListener;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.entity.WitheredSymbiontEntity;
import nonamecrackers2.witherstormmod.common.entity.SickenedCow;
import nonamecrackers2.witherstormmod.common.entity.SickenedPig;
import nonamecrackers2.witherstormmod.common.entity.SickenedChicken;
import nonamecrackers2.witherstormmod.common.entity.SickenedCreeper;
import nonamecrackers2.witherstormmod.common.entity.SickenedSpider;
import nonamecrackers2.witherstormmod.common.entity.SickenedSkeleton;
import nonamecrackers2.witherstormmod.common.entity.SickenedZombie;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.RegisterWorldInteractionsEvent;
import nonamecrackers2.witherstormmod.api.common.ai.witherstorm.WitherStormWorldInteractions;
import nonamecrackers2.witherstormmod.common.event.WitherStormModClusterInteractionEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import nonamecrackers2.witherstormmod.common.init.*;

@Mod(WitherStormMod.MODID)
public class WitherStormMod {
   public static final String MODID = "witherstormmod";

   public WitherStormMod(IEventBus modBus, ModContainer modContainer) {
      // Load the custom recipes consumed by the beacon's 16-slot inventory.
      NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
         event.addListener(BeaconItemCraftingReloadListener.INSTANCE));
      modContainer.registerConfig(ModConfig.Type.SERVER, WitherStormModConfig.SPEC);
      modContainer.registerConfig(ModConfig.Type.CLIENT, nonamecrackers2.witherstormmod.common.config.FormidibombClientConfig.SPEC);
      modBus.addListener((RegisterWorldInteractionsEvent event) ->
         WitherStormModClusterInteractionEvents.registerClusterInteractions(event));
      modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
         ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(WitherStormModBlocks.TAINTED_MUSHROOM.getId(), WitherStormModBlocks.POTTED_TAINTED_MUSHROOM);
         WitherStormWorldInteractions.initialize();
      }));
      WitherStormModAttachments.ATTACHMENTS.register(modBus);
      nonamecrackers2.witherstormmod.common.init.WitherStormModPotions.POTIONS.register(modBus);
      WitherStormModEffects.EFFECTS.register(modBus);
      WitherStormModParticleTypes.PARTICLE_TYPES.register(modBus);
      WitherStormModEntityTypes.ENTITIES.register(modBus);
      nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers.TRIGGERS.register(modBus);
      nonamecrackers2.witherstormmod.common.init.WitherStormModFeatures.FEATURES.register(modBus);
      nonamecrackers2.witherstormmod.common.init.WitherStormModStructures.TYPES.register(modBus);
      nonamecrackers2.witherstormmod.common.init.WitherStormModStructures.PIECES.register(modBus);
      WitherStormModBlockEntityTypes.BLOCK_ENTITIES.register(modBus);
      WitherStormModMenuTypes.MENU_TYPES.register(modBus);
      modBus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(WitherStormModEntityTypes.SICKENED_ZOMBIE.get(), SickenedZombie.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_SKELETON.get(), SickenedSkeleton.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_SPIDER.get(), SickenedSpider.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_CREEPER.get(), SickenedCreeper.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_COW.get(), SickenedCow.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_PIG.get(), SickenedPig.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_CHICKEN.get(), SickenedChicken.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_VILLAGER.get(), nonamecrackers2.witherstormmod.common.entity.SickenedVillager.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_PHANTOM.get(), nonamecrackers2.witherstormmod.common.entity.SickenedPhantom.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_PARROT.get(), nonamecrackers2.witherstormmod.common.entity.SickenedParrot.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_WOLF.get(), nonamecrackers2.witherstormmod.common.entity.SickenedWolf.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_CAT.get(), nonamecrackers2.witherstormmod.common.entity.SickenedCat.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW.get(), nonamecrackers2.witherstormmod.common.entity.SickenedMushroomCow.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_BEE.get(), nonamecrackers2.witherstormmod.common.entity.SickenedBee.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_PILLAGER.get(), nonamecrackers2.witherstormmod.common.entity.SickenedPillager.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_VINDICATOR.get(), nonamecrackers2.witherstormmod.common.entity.SickenedVindicator.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_IRON_GOLEM.get(), nonamecrackers2.witherstormmod.common.entity.SickenedIronGolem.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.SICKENED_SNOW_GOLEM.get(), nonamecrackers2.witherstormmod.common.entity.SickenedSnowGolem.createSickenedAttributes().build());
         event.put(WitherStormModEntityTypes.COMMAND_BLOCK.get(), nonamecrackers2.witherstormmod.common.entity.CommandBlockEntity.createAttributes().build());
         event.put(WitherStormModEntityTypes.WITHER_STORM_HEAD.get(), nonamecrackers2.witherstormmod.common.entity.WitherStormHeadEntity.createAttributes().build());
         event.put(WitherStormModEntityTypes.TENTACLE.get(), nonamecrackers2.witherstormmod.common.entity.TentacleEntity.createAttributes().build());
         event.put(WitherStormModEntityTypes.WITHERED_SYMBIONT.get(), WitheredSymbiontEntity.createAttributes().build());
         event.put(WitherStormModEntityTypes.WITHER_STORM.get(), WitherStormEntity.createStormAttributes().build());
         event.put(WitherStormModEntityTypes.WITHER_STORM_SEGMENT.get(),
         nonamecrackers2.witherstormmod.common.entity.WitherStormSegmentEntity.createSegmentAttributes().build());
      });
      WitherStormModSoundEvents.SOUND_EVENTS.register(modBus);
      WitherStormModBlocks.BLOCKS.register(modBus);
      WitherStormModItems.ITEMS.register(modBus);
      WitherStormModItems.TABS.register(modBus);
      WitherStormModRecipeSerializers.SERIALIZERS.register(modBus);
   }
}
