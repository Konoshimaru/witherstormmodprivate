package nonamecrackers2.witherstormmod.common.blockentity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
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

    public WitheredPhlegmBlockEntity(BlockPos pos, BlockState state) {
        super(WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WitheredPhlegmBlockEntity entity) {
        if (state.getValue(WitheredPhlegmBlock.POWERED) || entity.isEmpty()) return;
        AABB inner = new AABB(pos, pos.offset(1, 1, 1));
        List<ItemEntity> nearby = level.getEntitiesOfClass(ItemEntity.class, inner.inflate(8.0D));
        for (ItemEntity item : nearby) {
            if (!item.isAlive() || item.getItem().isEmpty()) continue;
            Vec3 center = Vec3.atCenterOf(pos);
            double distance = item.position().distanceTo(center);
            Vec3 pull = center.subtract(item.position()).normalize().scale(Math.max(1.0D - distance / 8.0D, 0.1D));
            Vec3 velocity = item.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D).add(pull.multiply(1.0D, 0.2D, 1.0D));
            item.setDeltaMovement(velocity);
            ((ServerChunkCache)level.getChunkSource()).broadcastAndSend(item, new ClientboundSetEntityMotionPacket(item));
            if (item.getBoundingBox().intersects(inner.inflate(0.5D))
                    && HopperBlockEntity.addItem(entity, item)) {
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    @Override public Component getDisplayName() {
        return customName != null ? customName : Component.translatable("container.witherstormmod.phlegm_block");
    }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new WitheredPhlegmMenu(id, inventory, this);
    }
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
    @Override public void clearContent() { items.clear(); setChanged(); }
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
        storedExperience = tag.getInt("StoredXp");
        if (tag.contains("CustomName")) customName = Component.Serializer.fromJson(tag.getString("CustomName"));
    }
}