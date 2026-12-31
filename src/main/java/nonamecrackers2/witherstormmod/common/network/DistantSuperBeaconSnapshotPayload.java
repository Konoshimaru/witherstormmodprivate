package nonamecrackers2.witherstormmod.common.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import nonamecrackers2.witherstormmod.common.blockentity.AbstractSuperBeaconBlockEntity;

/**
 * Presentation-only state for a main or support Beacon beam outside normal
 * block-entity render distance. No block, inventory or interaction state is sent.
 */
@EventBusSubscriber(modid = "witherstormmod", bus = EventBusSubscriber.Bus.MOD)
public record DistantSuperBeaconSnapshotPayload(
      ResourceLocation dimension, BlockPos pos, boolean active, int beamHeight,
      int red, int green, int blue, float beamWidth, float outerBeamWidth,
      float activation, boolean removed) implements CustomPacketPayload {
   private static final double MIN_SNAPSHOT_DISTANCE = 176.0D;
   private static final double MAX_SNAPSHOT_DISTANCE = 1024.0D;

   public static final Type<DistantSuperBeaconSnapshotPayload> TYPE =
      new Type<>(ResourceLocation.fromNamespaceAndPath("witherstormmod", "distant_super_beacon_snapshot"));

   public static final StreamCodec<RegistryFriendlyByteBuf, DistantSuperBeaconSnapshotPayload> CODEC =
      StreamCodec.of(
         (buffer, value) -> value.encode(buffer),
         DistantSuperBeaconSnapshotPayload::decode);

   private void encode(RegistryFriendlyByteBuf buffer) {
      buffer.writeResourceLocation(this.dimension);
      buffer.writeBlockPos(this.pos);
      buffer.writeBoolean(this.active);
      buffer.writeVarInt(this.beamHeight);
      buffer.writeVarInt(this.red);
      buffer.writeVarInt(this.green);
      buffer.writeVarInt(this.blue);
      buffer.writeFloat(this.beamWidth);
      buffer.writeFloat(this.outerBeamWidth);
      buffer.writeFloat(this.activation);
      buffer.writeBoolean(this.removed);
   }

   private static DistantSuperBeaconSnapshotPayload decode(RegistryFriendlyByteBuf buffer) {
      return new DistantSuperBeaconSnapshotPayload(
         buffer.readResourceLocation(),
         buffer.readBlockPos(),
         buffer.readBoolean(),
         buffer.readVarInt(),
         buffer.readVarInt(),
         buffer.readVarInt(),
         buffer.readVarInt(),
         buffer.readFloat(),
         buffer.readFloat(),
         buffer.readFloat(),
         buffer.readBoolean());
   }

   /** Sends only to players beyond the normal entity/BE visual range. */
   public static void sendSnapshot(ServerLevel level, AbstractSuperBeaconBlockEntity beacon) {
      BlockPos pos = beacon.getBlockPos();
      double x = (double) pos.getX() + 0.5D;
      double y = (double) pos.getY();
      double z = (double) pos.getZ() + 0.5D;
      double minDistanceSqr = MIN_SNAPSHOT_DISTANCE * MIN_SNAPSHOT_DISTANCE;
      double maxDistanceSqr = MAX_SNAPSHOT_DISTANCE * MAX_SNAPSHOT_DISTANCE;
      List<ServerPlayer> recipients = new ArrayList<>();

      for (ServerPlayer player : level.players()) {
         double distanceSqr = player.distanceToSqr(x, y, z);
         if (distanceSqr > minDistanceSqr && distanceSqr <= maxDistanceSqr) {
            recipients.add(player);
         }
      }
      if (recipients.isEmpty()) {
         return;
      }

      int[] color = beacon.getBeamColor();
      DistantSuperBeaconSnapshotPayload payload = new DistantSuperBeaconSnapshotPayload(
         level.dimension().location(), pos.immutable(),
         beacon.isActive() && beacon.getBeamHeight() > 0,
         beacon.getBeamHeight(), color[0], color[1], color[2],
         beacon.getThickness(), beacon.getOuterThickness(),
         beacon.getActivateAnimation(1.0F), false);

      for (ServerPlayer player : recipients) {
         PacketDistributor.sendToPlayer(player, payload);
      }
   }

   /** Immediately removes a distant client-side beam when its block entity is removed. */
   public static void sendRemoval(ServerLevel level, AbstractSuperBeaconBlockEntity beacon) {
      BlockPos pos = beacon.getBlockPos();
      double x = (double) pos.getX() + 0.5D;
      double y = (double) pos.getY();
      double z = (double) pos.getZ() + 0.5D;
      double minDistanceSqr = MIN_SNAPSHOT_DISTANCE * MIN_SNAPSHOT_DISTANCE;
      double maxDistanceSqr = MAX_SNAPSHOT_DISTANCE * MAX_SNAPSHOT_DISTANCE;
      int[] color = beacon.getBeamColor();
      DistantSuperBeaconSnapshotPayload payload = new DistantSuperBeaconSnapshotPayload(
         level.dimension().location(), pos.immutable(), false, 0,
         color[0], color[1], color[2], beacon.getThickness(), beacon.getOuterThickness(), 0.0F, true);
      for (ServerPlayer player : level.players()) {
         double distanceSqr = player.distanceToSqr(x, y, z);
         if (distanceSqr > minDistanceSqr && distanceSqr <= maxDistanceSqr) {
            PacketDistributor.sendToPlayer(player, payload);
         }
      }
   }

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1").playToClient(TYPE, CODEC, (payload, context) ->
         context.enqueueWork(() ->
            nonamecrackers2.witherstormmod.client.WitherStormDistantRenderer.acceptBeacon(payload)));
   }
}
