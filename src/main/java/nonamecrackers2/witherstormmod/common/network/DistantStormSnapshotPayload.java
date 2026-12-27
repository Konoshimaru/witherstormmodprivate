package nonamecrackers2.witherstormmod.common.network;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/**
 * Compact presentation-only state for a Wither Storm outside normal entity tracking range.
 * It intentionally omits targets, AI, inventory and gameplay-control state.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record DistantStormSnapshotPayload(
      ResourceLocation dimension, int entityId, CompoundTag snapshot) implements CustomPacketPayload {
   private static final double MAX_SNAPSHOT_DISTANCE = 1024.0D;

   public static final Type<DistantStormSnapshotPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "distant_storm_snapshot"));

   public static final StreamCodec<RegistryFriendlyByteBuf, DistantStormSnapshotPayload> CODEC =
      StreamCodec.of(
      (buffer, value) -> value.encode(buffer),
      DistantStormSnapshotPayload::decode);

   private void encode(RegistryFriendlyByteBuf buffer) {
      buffer.writeResourceLocation(this.dimension);
      buffer.writeVarInt(this.entityId);
      buffer.writeNbt(this.snapshot);
   }

   private static DistantStormSnapshotPayload decode(RegistryFriendlyByteBuf buffer) {
      ResourceLocation dimension = buffer.readResourceLocation();
      int entityId = buffer.readVarInt();
      CompoundTag snapshot = buffer.readNbt();
      return new DistantStormSnapshotPayload(
         dimension, entityId, snapshot == null ? new CompoundTag() : snapshot);
   }

   /**
    * Snapshot only when at least one player is close enough to benefit. The client's normal
    * entity tracker remains authoritative for players inside its ordinary tracking range.
    */
   public static void sendSnapshot(ServerLevel level, WitherStormEntity storm) {
      // EntityType.clientTrackingRange(10) covers roughly 160 blocks. Leave a small
      // margin so normal entity tracking remains authoritative before distant snapshots begin.
      final double normalTrackingDistanceSqr = 176.0D * 176.0D;
      final double maxDistanceSqr = MAX_SNAPSHOT_DISTANCE * MAX_SNAPSHOT_DISTANCE;
      List<ServerPlayer> recipients = new java.util.ArrayList<>();
      for (ServerPlayer player : level.players()) {
         double distanceSqr = player.distanceToSqr(storm);
         if (distanceSqr > normalTrackingDistanceSqr && distanceSqr <= maxDistanceSqr) {
            recipients.add(player);
         }
      }
      if (recipients.isEmpty()) {
         return;
      }

      DistantStormSnapshotPayload payload = new DistantStormSnapshotPayload(
         level.dimension().location(), storm.getId(), storm.createDistantRenderSnapshot());
      for (ServerPlayer player : recipients) {
         PacketDistributor.sendToPlayer(player, payload);
      }
   }

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) ->
         context.enqueueWork(() -> nonamecrackers2.witherstormmod.client.WitherStormDistantRenderer.accept(payload)));
   }
}
