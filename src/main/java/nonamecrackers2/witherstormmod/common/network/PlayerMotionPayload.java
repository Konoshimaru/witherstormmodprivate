package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Immediately synchronizes the Pulse spell's launch velocity to the affected player. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record PlayerMotionPayload(double x, double y, double z) implements CustomPacketPayload {
   public static final Type<PlayerMotionPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "player_motion"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PlayerMotionPayload> CODEC = StreamCodec.of(
      (buffer, payload) -> {
         buffer.writeDouble(payload.x);
         buffer.writeDouble(payload.y);
         buffer.writeDouble(payload.z);
      },
      buffer -> new PlayerMotionPayload(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> context.enqueueWork(
         () -> context.player().setDeltaMovement(new Vec3(payload.x, payload.y, payload.z))));
   }
}
