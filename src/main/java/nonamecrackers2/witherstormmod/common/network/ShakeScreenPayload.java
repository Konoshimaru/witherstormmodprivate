package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Shakes one player's camera. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record ShakeScreenPayload(float duration, float power) implements CustomPacketPayload {
   public static final Type<ShakeScreenPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "shake_screen"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ShakeScreenPayload> CODEC = StreamCodec.of(
      (buffer, payload) -> {
         buffer.writeFloat(payload.duration);
         buffer.writeFloat(payload.power);
      },
      buffer -> new ShakeScreenPayload(buffer.readFloat(), buffer.readFloat()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> context.enqueueWork(
         () -> nonamecrackers2.witherstormmod.client.FormidibombClientEffects.shake(payload.duration, payload.power)));
   }
}
