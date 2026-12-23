package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.sounds.SoundEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.block.WitheredPhlegmBlock;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;

public class WitheredPhlegmBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int SIZE = 25;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int storedExperience;
    private Component customName;

    // ContainerData transports signed 16-bit values. Split the XP total into
    // two unsigned words so values above 32,767 are not truncated by menu sync.
    private final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> storedExperience & 0xFFFF;
                case 1 -> (storedExperience >>> 16) & 0xFFFF;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            int word = value & 0xFFFF;
            if (index == 0)
                storedExperience = (storedExperience & 0xFFFF0000) | word;
            else if (index == 1)
                storedExperience = (storedExperience & 0x0000FFFF) | (word << 16);
            if (index == 0 || index == 1)
                storedExperience = Math.max(0, storedExperience);
        }
        @Override public int getCount() { return 2; }
    };

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override protected void onOpen(Level level, BlockPos pos, BlockState state) { level.playSound(null, pos, WitherStormModSounds.PHLEGM_OPEN.get(), SoundSource.BLOCKS, 1.0F, 1.0F); }
        @Override protected void onClose(Level level, BlockPos pos, BlockState state) { level.playSound(null, pos, WitherStormModSounds.PHLEGM_CLOSE.get(), SoundSource.BLOCKS, 1.0F, 1.0F); }
        @Override protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) { }
        @Override protected boolean isOwnContainer(Player player) {
            AbstractContainerMenu menu = player.containerMenu;
            return menu instanceof WitheredPhlegmMenu phlegmMenu && phlegmMenu.getContainer() == WitheredPhlegmBlockEntity.this;
        }
    };

    public WitheredPhlegmBlockEntity(BlockPos pos, BlockState state) {
        super(WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WitheredPhlegmBlockEntity entity) {
        // Reconcile opener state periodically even when random block ticks are disabled.
        // This keeps the shared open/close sounds correct after disconnects or stale menus.
        if (level.getGameTime() % 20L == 0L)
            entity.recheckOpen();

        if (state.getValue(WitheredPhlegmBlock.POWERED))
            return;

        // XP collection is independent of the item inventory's capacity.
        AABB inner = new AABB(pos, pos.offset(1, 1, 1));
        AABB attractionArea = inner.inflate(8.0D);
        Vec3 center = Vec3.atCenterOf(pos);
        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, attractionArea);
        for (ExperienceOrb orb : orbs) {
            if (!orb.isAlive())
                continue;
            double distance = orb.position().distanceTo(center);
            Vec3 pull = center.subtract(orb.position()).normalize()
                .scale(Math.max(1.0D - distance / 8.0D, 0.1D));
            Vec3 velocity = orb.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
                .add(pull.multiply(1.0D, 0.2D, 1.0D));
            orb.setDeltaMovement(velocity);
            ((ServerChunkCache)level.getChunkSource()).broadcastAndSend(
                orb, new ClientboundSetEntityMotionPacket(orb));
            if (orb.getBoundingBox().intersects(inner.inflate(0.5D))) {
                int value = Math.max(0, orb.getValue());
                if (value > 0) {
                    entity.storedExperience = (int)Math.min(Integer.MAX_VALUE,
                        (long)entity.storedExperience + value);
                    entity.setChanged();
                }
                orb.discard();
            }
        }

        // Item suction stops only when all 25 slots are occupied.
        if (entity.isFull())
            return;
        List<ItemEntity> nearby = level.getEntitiesOfClass(ItemEntity.class, attractionArea);
        for (ItemEntity item : nearby) {
            if (!item.isAlive() || item.getItem().isEmpty())
                continue;
            double distance = item.position().distanceTo(center);
            Vec3 pull = center.subtract(item.position()).normalize()
                .scale(Math.max(1.0D - distance / 8.0D, 0.1D));
            Vec3 velocity = item.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
                .add(pull.multiply(1.0D, 0.2D, 1.0D));
            item.setDeltaMovement(velocity);
            ((ServerChunkCache)level.getChunkSource()).broadcastAndSend(
                item, new ClientboundSetEntityMotionPacket(item));
            if (item.getBoundingBox().intersects(inner.inflate(0.5D))
                    && HopperBlockEntity.addItem(entity, item)) {
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    private boolean isFull() {
        return items.stream().noneMatch(ItemStack::isEmpty);
    }

    @Override public Component getDisplayName() {
        return customName != null ? customName : Component.translatable("container.witherstormmod.phlegm_block");
    }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new WitheredPhlegmMenu(id, inventory, this, dataAccess);
    }
    public Container getContainer() { return this; }
    @Override public int getContainerSize() { return SIZE; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
            updateComparatorOutput();
        }
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(items, slot);
        if (!result.isEmpty()) updateComparatorOutput();
        return result;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
        updateComparatorOutput();
    }
    @Override public boolean stillValid(Player player) {
        return !isRemoved() && player.distanceToSqr(worldPosition.getX()+0.5D, worldPosition.getY()+0.5D, worldPosition.getZ()+0.5D) <= 64.0D;
    }
    @Override public void clearContent() {
        // NonNullList.withSize is fixed-size; clear() is unsupported.
        for (int slot = 0; slot < items.size(); slot++)
            items.set(slot, ItemStack.EMPTY);
        setChanged();
        updateComparatorOutput();
    }

    private void updateComparatorOutput() {
        if (level != null && !level.isClientSide)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }
    @Override public void startOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null)
            openersCounter.incrementOpeners(player, level, worldPosition, getBlockState());
    }
    @Override public void stopOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null)
            openersCounter.decrementOpeners(player, level, worldPosition, getBlockState());
    }
    public void recheckOpen() {
        if (!isRemoved() && level != null)
            openersCounter.recheckOpeners(level, worldPosition, getBlockState());
    }
    @Override public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
    public void setCustomName(Component name) { customName = name; setChanged(); }
    public int getStoredXp() { return storedExperience; }
    public void setStoredXp(int xp) { storedExperience = Math.max(0, xp); setChanged(); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("StoredXp", storedExperience);
        if (customName != null) tag.putString("CustomName", Component.Serializer.toJson(customName));
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, items);
        storedExperience = Math.max(0, tag.getInt("StoredXp"));
        customName = tag.contains("CustomName") ? Component.Serializer.fromJson(tag.getString("CustomName")) : null;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("StoredXp", storedExperience);
        if (customName != null) tag.putString("CustomName", Component.Serializer.toJson(customName));
        return tag;
    }
}