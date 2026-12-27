package nonamecrackers2.witherstormmod.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;
import nonamecrackers2.witherstormmod.common.item.FormidiBladeItem;

@EventBusSubscriber(modid = "witherstormmod", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FormidiBladeProperty {
   private FormidiBladeProperty() {
   }

   @SubscribeEvent
   public static void setup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> ItemProperties.register(WitherStormModItems.FORMIDI_BLADE.get(),
         ResourceLocation.fromNamespaceAndPath("witherstormmod", "anim"), new ClampedItemPropertyFunction() {
            /** The model uses values above 1, which the clamped call would cut off. */
            @Override
            @SuppressWarnings("deprecation")
            public float call(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
               return unclampedCall(stack, level, entity, seed);
            }

            @Override
            public float unclampedCall(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
               if (entity == null) return 0.0F;
               float charging = entity.isUsingItem() && entity.getUseItem() == stack
                  ? Math.min(entity.getTicksUsingItem() / 40.0F, 1.0F) : 0.0F;
               return Math.max(FormidiBladeItem.storedPower(stack), charging);
            }
         }));
   }
}
