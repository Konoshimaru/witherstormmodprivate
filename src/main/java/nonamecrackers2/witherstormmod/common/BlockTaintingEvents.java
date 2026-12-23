package nonamecrackers2.witherstormmod.common;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import nonamecrackers2.witherstormmod.common.world.tainting.BlockTaintingReloadListener;
import nonamecrackers2.witherstormmod.common.recipe.BeaconItemCraftingReloadListener;
import nonamecrackers2.witherstormmod.common.world.tainting.MobConversionReloadListener;

/** Hooks the original block-taint rules into server datapack reloads and splash-potion impacts. */
@EventBusSubscriber(modid = "witherstormmod")
public final class BlockTaintingEvents {
   private BlockTaintingEvents() {
   }

   @SubscribeEvent
   public static void onAddReloadListeners(AddReloadListenerEvent event) {
      event.addListener(BlockTaintingReloadListener.INSTANCE);
      event.addListener(BeaconItemCraftingReloadListener.INSTANCE);
      event.addListener(MobConversionReloadListener.INSTANCE);
   }

   @SubscribeEvent
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      if (!(event.getProjectile() instanceof ThrownPotion potion)
            || potion.level().isClientSide
            || !(event.getRayTraceResult() instanceof BlockHitResult hit)) {
         return;
      }

      PotionContents contents = potion.getItem().get(DataComponents.POTION_CONTENTS);
      if (contents == null) {
         return;
      }

      BoundingBox bounds = new BoundingBox(hit.getBlockPos()).inflatedBy(1);
      BlockTaintingReloadListener.INSTANCE.convertBlocks(bounds, potion.level(), contents);
   }
}
