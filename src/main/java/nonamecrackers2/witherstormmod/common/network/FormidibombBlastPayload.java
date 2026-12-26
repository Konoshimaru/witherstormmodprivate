package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells every player in the dimension that a Formidibomb went off. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record FormidibombBlastPayload(double x, double y, double z) implements CustomPacketPayload {
   public static final Type<FormidibombBlastPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "formidibomb_blast"));
   public static final StreamCodec<RegistryFriendlyByteBuf, FormidibombBlastPayload> CODEC = StreamCodec.of(
      (buffer, payload) -> {
         buffer.writeDouble(payload.x);
         buffer.writeDouble(payload.y);
         buffer.writeDouble(payload.z);
      },
      buffer -> new FormidibombBlastPayload(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> context.enqueueWork(
         () -> nonamecrackers2.witherstormmod.client.FormidibombClientEffects.blast(payload.x, payload.y, payload.z)));
   }
}
