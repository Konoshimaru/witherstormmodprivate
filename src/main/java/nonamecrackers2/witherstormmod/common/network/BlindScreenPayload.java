package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Fades one player's screen to white and back. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record BlindScreenPayload(int duration, int fadeIn, int fadeOut) implements CustomPacketPayload {
   public static final Type<BlindScreenPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "blind_screen"));
   public static final StreamCodec<RegistryFriendlyByteBuf, BlindScreenPayload> CODEC = StreamCodec.of(
      (buffer, payload) -> {
         buffer.writeVarInt(payload.duration);
         buffer.writeVarInt(payload.fadeIn);
         buffer.writeVarInt(payload.fadeOut);
      },
      buffer -> new BlindScreenPayload(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> context.enqueueWork(
         () -> nonamecrackers2.witherstormmod.client.ScreenBlinder.blind(payload.duration, payload.fadeIn, payload.fadeOut)));
   }
}
