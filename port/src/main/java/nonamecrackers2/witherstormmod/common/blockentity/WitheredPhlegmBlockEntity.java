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
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerOpenersCounter;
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
    private static final double PULL_RADIUS = 8.0D;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int storedExperience;
    private Component customName;

    // ContainerData transports signed 16-bit values; split the XP count into two words.
    private final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> storedExperience & 0xFFFF;
                case 1 -> (storedExperience >>> 16) & 0xFFFF;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) {
            int low = storedExperience & 0xFFFF;
            int high = (storedExperience >>> 16) & 0xFFFF;
            if (index == 0) low = value & 0xFFFF;
            if (index == 1) high = value & 0xFFFF;
            storedExperience = (high << 16) | low;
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
        if (state.getValue(WitheredPhlegmBlock.POWERED)) return;
        AABB bounds = new AABB(pos);
        Vec3 center = Vec3.atCenterOf(pos);

        // Item collection and XP collection are independent: a full inventory
        // must not prevent the block from absorbing experience orbs.
        if (!entity.isInventoryFull()) {
            List<ItemEntity> nearbyItems = level.getEntitiesOfClass(ItemEntity.class, bounds.inflate(PULL_RADIUS));
            for (ItemEntity item : nearbyItems) {
                if (!item.isAlive() || item.getItem().isEmpty()) continue;
                Vec3 offset = center.subtract(item.position());
                double distance = offset.length();
                if (distance > PULL_RADIUS) continue;
                Vec3 pull = offset.normalize().scale(Math.max(1.0D - distance / PULL_RADIUS, 0.1D));
                Vec3 velocity = item.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
                    .add(pull.multiply(1.0D, 0.2D, 1.0D));
                item.setDeltaMovement(velocity);
                ((ServerChunkCache)level.getChunkSource()).broadcastAndSend(item, new ClientboundSetEntityMotionPacket(item));
                if (item.getBoundingBox().intersects(bounds.inflate(0.5D))
                        && HopperBlockEntity.addItem(entity, item)) {
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }

        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, bounds.inflate(PULL_RADIUS))) {
            int value = orb.getValue();
            if (!orb.isAlive() || value <= 0 || (long)entity.storedExperience + value > Integer.MAX_VALUE) continue;
            Vec3 offset = center.subtract(orb.position());
            double distance = offset.length();
            if (distance > PULL_RADIUS) continue;
            Vec3 pull = offset.normalize().scale(Math.max(1.0D - distance / PULL_RADIUS, 0.1D));
            Vec3 velocity = orb.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
                .add(pull.multiply(1.0D, 0.2D, 1.0D));
            orb.setDeltaMovement(velocity);
            ((ServerChunkCache)level.getChunkSource()).broadcastAndSend(orb, new ClientboundSetEntityMotionPacket(orb));
            if (orb.getBoundingBox().intersects(bounds.inflate(0.5D))) {
                entity.addStoredXp(value);
                orb.discard();
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);
            }
        }
    }

    private boolean isInventoryFull() {
        for (ItemStack stack : items) {
            if (stack.isEmpty() || stack.getCount() < Math.min(getMaxStackSize(), stack.getMaxStackSize()))
                return false;
        }
        return true;
    }

    public void addStoredXp(int amount) {
        if (amount <= 0) return;
        long total = (long)storedExperience + amount;
        setStoredXp((int)Math.min(Integer.MAX_VALUE, total));
    }
    public int takeStoredXp() {
        int amount = storedExperience;
        if (amount > 0) setStoredXp(0);
        return amount;
    }
    public int getStoredXp() { return storedExperience; }
    public void setStoredXp(int xp) { storedExperience = Math.max(0, xp); setChanged(); }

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
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return !isRemoved() && player.distanceToSqr(worldPosition.getX()+0.5D, worldPosition.getY()+0.5D, worldPosition.getZ()+0.5D) <= 64.0D;
    }
    @Override public void clearContent() {
        for (int slot = 0; slot < items.size(); slot++) items.set(slot, ItemStack.EMPTY);
        setChanged();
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
