package nonamecrackers2.witherstormmod.common.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Applies Pulse's server-authoritative launch velocity to the receiving player's own client entity. */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record PlayerMotionPayload(Vec3 motion) implements CustomPacketPayload {
   public static final Type<PlayerMotionPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "player_motion"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PlayerMotionPayload> CODEC = StreamCodec.of(
      (buffer, payload) -> {
         buffer.writeDouble(payload.motion.x);
         buffer.writeDouble(payload.motion.y);
         buffer.writeDouble(payload.motion.z);
      },
      buffer -> new PlayerMotionPayload(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()))
   );

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> context.enqueueWork(() -> {
         var player = Minecraft.getInstance().player;
         if (player != null) player.setDeltaMovement(payload.motion);
      }));
   }
}
