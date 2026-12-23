package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

import java.util.Objects;

public class WitheredSupportBeaconBlockEntity extends BlockEntity {
    private static final ResourceLocation[] BASE_TAGS = {
        new ResourceLocation(WitherStormMod.MODID, "aqua_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "gray_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "green_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "red_support_base")
    };

    private int color = -1;
    private int ticks;
    private BlockPos connectedBeacon;

    public WitheredSupportBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(WitherStormModBlockEntityTypes.WITHERED_SUPPORT_BEACON.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WitheredSupportBeaconBlockEntity beacon) {
        if (level.isClientSide || ++beacon.ticks % 20 != 0)
            return;

        int nextColor = beacon.findColor();
        BlockPos nextBeacon = beacon.findNearbyBeacon();
        if (nextColor != beacon.color || !Objects.equals(nextBeacon, beacon.connectedBeacon)) {
            beacon.color = nextColor;
            beacon.connectedBeacon = nextBeacon;
            beacon.setChanged();
        }

        if (nextColor < 0 || nextBeacon == null)
            return;

        BlockEntity raw = level.getBlockEntity(nextBeacon);
        if (!(raw instanceof WitheredBeaconBlockEntity main) || !main.isActive())
            return;

        var effect = main.getSelectedEffect();
        if (effect == null)
            return;

        double centerX = nextBeacon.getX() + 0.5D;
        double centerZ = nextBeacon.getZ() + 0.5D;
        double axis = Math.atan2(pos.getZ() + 0.5D - centerZ, pos.getX() + 0.5D - centerX);
        AABB area = new AABB(nextBeacon).inflate(128.0D, level.getMaxBuildHeight(), 128.0D);
        int amplifier = Math.max(0, main.getBeaconLevel() - 1);

        for (Player player : level.getEntitiesOfClass(Player.class, area)) {
            double dx = player.getX() - centerX;
            double dz = player.getZ() - centerZ;
            if (dx * dx + dz * dz > 16384.0D)
                continue;
            double angle = Math.atan2(dz, dx);
            double difference = Math.atan2(Math.sin(angle - axis), Math.cos(angle - axis));
            if (Math.abs(difference) <= Math.PI / 4.0D)
                player.addEffect(new MobEffectInstance(effect, 205, amplifier, true, true));
        }
    }

    private int findColor() {
        if (level == null)
            return -1;

        for (int colorIndex = 0; colorIndex < BASE_TAGS.length; colorIndex++) {
            var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, BASE_TAGS[colorIndex]);
            boolean complete = true;
            for (int x = -1; x <= 1 && complete; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (!level.getBlockState(worldPosition.offset(x, -1, z)).is(tag)) {
                        complete = false;
                        break;
                    }
                }
            }
            if (complete)
                return colorIndex;
        }
        return -1;
    }

    private BlockPos findNearbyBeacon() {
        if (level == null)
            return null;

        BlockPos nearest = null;
        double nearestDistance = 25.0001D;
        for (int x = -5; x <= 5; x++) {
            for (int y = -5; y <= 5; y++) {
                for (int z = -5; z <= 5; z++) {
                    BlockPos candidate = worldPosition.offset(x, y, z);
                    BlockEntity entity = level.getBlockEntity(candidate);
                    if (entity instanceof WitheredBeaconBlockEntity beacon && beacon.isActive()) {
                        double distance = candidate.distSqr(worldPosition);
                        if (distance <= 25.0D && distance < nearestDistance) {
                            nearest = candidate.immutable();
                            nearestDistance = distance;
                        }
                    }
                }
            }
        }
        return nearest;
    }

    public boolean isActive() { return color >= 0 && connectedBeacon != null; }
    public int getColor() { return color; }
    public BlockPos getConnectedBeacon() { return connectedBeacon; }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("SupportColor", color);
        if (connectedBeacon != null)
            tag.putLong("ConnectedBeacon", connectedBeacon.asLong());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        color = tag.getInt("SupportColor");
        connectedBeacon = tag.contains("ConnectedBeacon") ? BlockPos.of(tag.getLong("ConnectedBeacon")) : null;
    }
}
