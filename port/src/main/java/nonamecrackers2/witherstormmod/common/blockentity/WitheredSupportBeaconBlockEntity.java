package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.LockCode;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.WitherStormMod;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredSupportBeaconMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

import java.util.List;
import java.util.Objects;

/**
 * A support beacon is reciprocally linked by a nearby main beacon, detects its
 * colored 3x3 base, and applies its selected effect in a 90-degree sector.
 */
public class WitheredSupportBeaconBlockEntity extends BlockEntity implements MenuProvider {
    // Match the reference color order: AQUA, GREEN, GRAY, RED.
    private static final ResourceLocation[] BASE_TAGS = {
        new ResourceLocation(WitherStormMod.MODID, "aqua_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "green_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "gray_support_base"),
        new ResourceLocation(WitherStormMod.MODID, "red_support_base")
    };

    private static final List<MobEffect>[] COLOR_EFFECTS = new List[] {
        List.of(MobEffects.NIGHT_VISION, MobEffects.WATER_BREATHING, MobEffects.DIG_SPEED),
        List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DOLPHINS_GRACE, MobEffects.JUMP),
        List.of(MobEffects.DAMAGE_BOOST, MobEffects.INVISIBILITY, MobEffects.FIRE_RESISTANCE),
        List.of(MobEffects.DAMAGE_RESISTANCE, MobEffects.REGENERATION, MobEffects.SATURATION)
    };

    private int color = -1;
    private int ticks;
    private int activationTime;
    private int beamHeight;
    private float activateAnim;
    private float activateAnimO;
    private boolean active;
    private int beaconLevel;
    private int cooldown;
    private boolean showWorkingArea;
    private MobEffect selectedEffect;
    private Component customName;
    private LockCode lockKey = LockCode.NO_LOCK;
    private BlockPos connectedBeacon;

    private final ContainerData menuData = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> beaconLevel;
                case 1 -> selectedEffect == null ? -1 : BuiltInRegistries.MOB_EFFECT.getId(selectedEffect);
                case 2 -> showWorkingArea ? 1 : 0;
                case 3 -> cooldown;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            switch (index) {
                case 0 -> beaconLevel = Math.max(0, Math.min(4, value));
                case 1 -> selectedEffect = BuiltInRegistries.MOB_EFFECT.byId(value);
                case 2 -> showWorkingArea = value != 0;
                case 3 -> cooldown = Math.max(0, value);
                default -> { }
            }
        }
        @Override public int getCount() { return 4; }
    };

    public WitheredSupportBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(WitherStormModBlockEntityTypes.WITHERED_SUPPORT_BEACON.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WitheredSupportBeaconBlockEntity beacon) {
        beacon.ticks++;
        // The shared beacon animation advances on both logical sides, as in the
        // original abstract beacon ticker. Server-only discovery/effects follow below.
        beacon.activateAnimO = beacon.activateAnim;
        if (beacon.active)
            beacon.activateAnim += (1.0F - beacon.activateAnim) / 8.0F;
        else
            beacon.activateAnim += (0.0F - beacon.activateAnim) / 8.0F;
        // The reference increments activation time after the power-up climax,
        // then accelerates the beam by activationTime / 2 each tick.
        beacon.activationTime++;
        if (beacon.beamHeight < 1024)
            beacon.beamHeight = Math.min(1024, beacon.beamHeight + beacon.activationTime / 2);
        if (level.isClientSide)
            return;
        if (beacon.cooldown > 0)
            beacon.cooldown--;
        int nextColor = beacon.findColor();
        BlockPos nextBeacon = beacon.findNearbyBeacon();
        boolean changed = nextColor != beacon.color || !Objects.equals(nextBeacon, beacon.connectedBeacon);
        if (changed) {
            beacon.color = nextColor;
            beacon.connectedBeacon = nextBeacon;
            if (nextColor < 0 || !beacon.getValidEffects().contains(beacon.selectedEffect))
                beacon.selectedEffect = null;
        }
        boolean nextActive = nextColor >= 0 && nextBeacon != null;
        if (nextActive != beacon.active) {
            beacon.active = nextActive;
            if (nextActive) {
                beacon.activationTime = 0;
                beacon.beamHeight = 0;
            }
            changed = true;
        }

        WitheredBeaconBlockEntity main = beacon.getConnectedBeaconEntity();
        if (main == null) {
            if (beacon.beaconLevel != 0 || beacon.showWorkingArea) {
                beacon.beaconLevel = 0;
                beacon.showWorkingArea = false;
                changed = true;
            }
        } else {
            if (beacon.beaconLevel != main.getBeaconLevel()) {
                beacon.beaconLevel = main.getBeaconLevel();
                changed = true;
            }
            if (beacon.showWorkingArea != main.showWorkingArea()) {
                beacon.showWorkingArea = main.showWorkingArea();
                changed = true;
            }
        }

        if (changed)
            beacon.setChanged();

        if (main == null || beacon.color < 0 || beacon.selectedEffect == null)
            return;

        double centerX = nextBeacon.getX() + 0.5D;
        double centerZ = nextBeacon.getZ() + 0.5D;
        double axis = Math.atan2(pos.getX() + 0.5D - centerX, pos.getZ() + 0.5D - centerZ);
        int amplifier = main.getBeaconLevel() - 1;

        // The original support beacon applies its effect to players in its full
        // 90-degree sector; unlike the main beacon, it does not impose a 128-block cap.
        for (Player player : level.players()) {
            double dx = player.getX() - centerX;
            double dz = player.getZ() - centerZ;
            double angle = Math.atan2(dx, dz);
            double difference = Math.atan2(Math.sin(angle - axis), Math.cos(angle - axis));
            if (Math.abs(difference) <= Math.PI / 4.0D)
                player.addEffect(new MobEffectInstance(beacon.selectedEffect, 205, amplifier, true, true));
        }
    }

    private int findColor() {
        if (level == null)
            return -1;

        for (int colorIndex = 0; colorIndex < BASE_TAGS.length; colorIndex++) {
            TagKey<net.minecraft.world.level.block.Block> tag =
                TagKey.create(Registries.BLOCK, BASE_TAGS[colorIndex]);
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
                    double distance = candidate.distSqr(worldPosition);
                    // Skip positions outside the five-block connection sphere before
                    // asking the level for a block entity.
                    if (distance > 25.0D || distance >= nearestDistance)
                        continue;
                    BlockEntity entity = level.getBlockEntity(candidate);
                    if (entity instanceof WitheredBeaconBlockEntity beacon && beacon.isConnected(worldPosition)) {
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

    public List<MobEffect> getValidEffects() {
        return color >= 0 && color < COLOR_EFFECTS.length ? COLOR_EFFECTS[color] : List.of();
    }

    public void setSelectedEffect(MobEffect effect) {
        if (cooldown > 0 || !getValidEffects().contains(effect))
            return;
        selectedEffect = effect;
        cooldown = 200;
        setChanged();
    }

    public void clearSelectedEffect() {
        selectedEffect = null;
        setChanged();
    }

    public void cycleEffect() {
        List<MobEffect> effects = getValidEffects();
        if (effects.isEmpty() || cooldown > 0)
            return;
        int current = effects.indexOf(selectedEffect);
        setSelectedEffect(effects.get((current + 1) % effects.size()));
    }

    public void toggleWorkingArea() {
        WitheredBeaconBlockEntity main = getConnectedBeaconEntity();
        if (main != null) {
            main.toggleWorkingArea();
            showWorkingArea = main.showWorkingArea();
            setChanged();
        }
    }

    public WitheredBeaconBlockEntity getConnectedBeaconEntity() {
        if (level == null || connectedBeacon == null)
            return null;
        if (connectedBeacon.distSqr(worldPosition) > 25.0D)
            return null;
        BlockEntity entity = level.getBlockEntity(connectedBeacon);
        return entity instanceof WitheredBeaconBlockEntity beacon
            && beacon.getLevel() == level && beacon.isConnected(worldPosition) ? beacon : null;
    }

    // Reference activation is based on a valid color base and reciprocal main-beacon
    // connection. Main-beacon tier is tracked separately and may legitimately be zero.
    public boolean isActive() { return active; }
    public int getTicks() { return ticks; }
    public int getBeamHeight() { return beamHeight; }
    public float getActivateAnimation(float partialTick) {
        return activateAnimO + (activateAnim - activateAnimO) * partialTick;
    }
    public int getColor() { return color; }
    public int getBeaconLevel() { return beaconLevel; }
    public int getCooldown() { return cooldown; }
    public boolean showWorkingArea() { return showWorkingArea; }
    public MobEffect getSelectedEffect() { return selectedEffect; }
    public BlockPos getConnectedBeacon() { return connectedBeacon; }
    public ContainerData getMenuData() { return menuData; }

    @Override public Component getDisplayName() {
        return customName != null ? customName : Component.translatable("container.witherstormmod.withered_support_beacon");
    }

    public void setCustomName(Component name) {
        customName = name;
        setChanged();
    }

    public boolean canPlayerUnlock(Player player) {
        return BaseContainerBlockEntity.canUnlock(player, lockKey, getDisplayName());
    }

    public void setLockKey(LockCode key) {
        lockKey = key == null ? LockCode.NO_LOCK : key;
        setChanged();
    }

    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return canPlayerUnlock(player) ? new WitheredSupportBeaconMenu(id, inventory, this, menuData) : null;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("SupportColor", color);
        tag.putInt("ActivationTime", activationTime);
        tag.putInt("BeamHeight", beamHeight);
        tag.putFloat("ActivationAnim", activateAnim);
        tag.putBoolean("IsActive", active);
        tag.putInt("BeaconTicks", ticks);
        tag.putInt("BeaconLevel", beaconLevel);
        tag.putInt("SupportCooldown", cooldown);
        tag.putBoolean("ShowWorkingArea", showWorkingArea);
        if (customName != null) tag.putString("CustomName", Component.Serializer.toJson(customName));
        lockKey.addToTag(tag);
        if (selectedEffect != null) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(selectedEffect);
            if (id != null) tag.putString("SelectedEffect", id.toString());
        }
        if (connectedBeacon != null)
            tag.putLong("ConnectedBeacon", connectedBeacon.asLong());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        color = tag.contains("SupportColor") ? tag.getInt("SupportColor") : -1;
        activationTime = Math.max(0, tag.getInt("ActivationTime"));
        beamHeight = Math.max(0, Math.min(1024, tag.getInt("BeamHeight")));
        activateAnim = tag.getFloat("ActivationAnim");
        activateAnimO = activateAnim;
        active = tag.contains("IsActive") ? tag.getBoolean("IsActive") : color >= 0 && tag.contains("ConnectedBeacon");
        ticks = Math.max(0, tag.getInt("BeaconTicks"));
        beaconLevel = Math.max(0, Math.min(4, tag.getInt("BeaconLevel")));
        cooldown = Math.max(0, tag.getInt("SupportCooldown"));
        showWorkingArea = tag.getBoolean("ShowWorkingArea");
        customName = tag.contains("CustomName") ? Component.Serializer.fromJson(tag.getString("CustomName")) : null;
        lockKey = LockCode.fromTag(tag);
        connectedBeacon = tag.contains("ConnectedBeacon") ? BlockPos.of(tag.getLong("ConnectedBeacon")) : null;
        ResourceLocation effectId = ResourceLocation.tryParse(tag.getString("SelectedEffect"));
        selectedEffect = effectId == null ? null : BuiltInRegistries.MOB_EFFECT.get(effectId);
        if (!getValidEffects().contains(selectedEffect))
            selectedEffect = null;
    }
}
