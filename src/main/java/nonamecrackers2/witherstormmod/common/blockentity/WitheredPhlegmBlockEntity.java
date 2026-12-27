package nonamecrackers2.witherstormmod.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerChunkCache;
import nonamecrackers2.witherstormmod.common.block.WitheredPhlegmBlock;
import nonamecrackers2.witherstormmod.common.blockentity.inventory.WitheredPhlegmMenu;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlockEntityTypes;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;

public class WitheredPhlegmBlockEntity extends RandomizableContainerBlockEntity {
   public static final int CONTAINER_SIZE = 25;
   private static final double ITEM_PULL_RADIUS = 8.0D;
   private NonNullList<net.minecraft.world.item.ItemStack> items =
      NonNullList.withSize(CONTAINER_SIZE, net.minecraft.world.item.ItemStack.EMPTY);
   private int storedExperience;
   private String clusterName = "";

   // Container data values are sent as 16-bit integers. Split the XP total so
   // the complete non-negative 32-bit amount survives menu synchronization.
   private final ContainerData dataAccess = new ContainerData() {
      @Override
      public void set(int slot, int value) {
         int low = WitheredPhlegmBlockEntity.this.storedExperience & 0xFFFF;
         int high = (WitheredPhlegmBlockEntity.this.storedExperience >>> 16) & 0xFFFF;
         if (slot == 0) {
            low = value & 0xFFFF;
         } else if (slot == 1) {
            high = value & 0xFFFF;
         }
         WitheredPhlegmBlockEntity.this.storedExperience = (high << 16) | low;
      }

      @Override
      public int getCount() {
         return 2;
      }

      @Override
      public int get(int slot) {
         return switch (slot) {
            case 0 -> WitheredPhlegmBlockEntity.this.storedExperience & 0xFFFF;
            case 1 -> (WitheredPhlegmBlockEntity.this.storedExperience >>> 16) & 0xFFFF;
            default -> 0;
         };
      }
   };

   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
      }

      @Override
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         level.playSound(null, pos, WitherStormModSoundEvents.WITHERED_PHLEGM_BLOCK_OPEN.get(),
            SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      @Override
      protected void onClose(Level level, BlockPos pos, BlockState state) {
         level.playSound(null, pos, WitherStormModSoundEvents.WITHERED_PHLEGM_BLOCK_CLOSE.get(),
            SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      @Override
      protected boolean isOwnContainer(Player player) {
         return player.containerMenu instanceof WitheredPhlegmMenu menu && menu.getContainer() == WitheredPhlegmBlockEntity.this;
      }
   };

   public WitheredPhlegmBlockEntity(BlockPos pos, BlockState state) {
      super(WitherStormModBlockEntityTypes.WITHERED_PHLEGM.get(), pos, state);
   }

   @Override
   public int getContainerSize() {
      return CONTAINER_SIZE;
   }

   @Override
   protected NonNullList<net.minecraft.world.item.ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected void setItems(NonNullList<net.minecraft.world.item.ItemStack> items) {
      this.items = items;
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.witherstormmod.phlegm_block");
   }

   @Override
   public Component getCustomName() {
      return this.clusterName.isBlank() ? super.getCustomName() : Component.literal(this.clusterName);
   }

   @Override
   public Component getName() {
      Component customName = this.getCustomName();
      return customName != null ? customName : this.getDefaultName();
   }

   public void setClusterName(String name) {
      this.clusterName = name == null ? "" : name;
      this.setChanged();
   }

   @Override
   protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
      return new WitheredPhlegmMenu(id, inventory, this, this.dataAccess);
   }

   @Override
   public void startOpen(Player player) {
      if (!this.isRemoved() && !player.isSpectator()) {
         this.openersCounter.incrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   public void stopOpen(Player player) {
      if (!this.isRemoved() && !player.isSpectator()) {
         this.openersCounter.decrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.items = NonNullList.withSize(this.getContainerSize(), net.minecraft.world.item.ItemStack.EMPTY);
      if (!this.tryLoadLootTable(tag)) {
         ContainerHelper.loadAllItems(tag, this.items, registries);
      }
      this.storedExperience = tag.getInt("StoredXp");
      this.clusterName = tag.getString("PhlegmClusterName");
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      if (!this.trySaveLootTable(tag)) {
         ContainerHelper.saveAllItems(tag, this.items, registries);
      }
      tag.putInt("StoredXp", this.storedExperience);
      tag.putString("PhlegmClusterName", this.clusterName);
   }

   @Override
   public void setChanged() {
      super.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   private boolean isInventoryFull() {
      for (ItemStack stack : this.items) {
         if (stack.isEmpty() || stack.getCount() < Math.min(this.getMaxStackSize(), stack.getMaxStackSize())) {
            return false;
         }
      }
      return true;
   }

   public int getStoredXp() {
      return this.storedExperience;
   }

   public void setStoredXp(int experience) {
      this.storedExperience = Math.max(0, experience);
      this.setChanged();
   }

   public void addStoredXp(int experience) {
      if (experience <= 0) {
         return;
      }
      long total = (long)this.storedExperience + experience;
      this.setStoredXp((int)Math.min(Integer.MAX_VALUE, total));
   }

   public int takeStoredXp() {
      int amount = this.storedExperience;
      if (amount > 0) {
         this.setStoredXp(0);
      }
      return amount;
   }

   public void recheckOpeners() {
      if (!this.isRemoved() && this.level != null) {
         this.openersCounter.recheckOpeners(this.level, this.getBlockPos(), this.getBlockState());
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, WitheredPhlegmBlockEntity entity) {
      if (state.getValue(WitheredPhlegmBlock.POWERED)) {
         return;
      }

      AABB containerBounds = new AABB(pos);
      Vec3 center = Vec3.atCenterOf(pos);

      // Item collection is independent of XP collection: a full inventory should
      // not prevent the block from absorbing experience orbs.
      if (!entity.isInventoryFull()) {
         for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, containerBounds.inflate(ITEM_PULL_RADIUS))) {
            if (!item.isAlive() || item.getItem().isEmpty()) {
               continue;
            }

            Vec3 offset = center.subtract(item.position());
            double distance = offset.length();
            if (distance > ITEM_PULL_RADIUS) {
               continue;
            }

            Vec3 pull = offset.normalize().scale(Math.max(1.0D - distance / ITEM_PULL_RADIUS, 0.1D));
            Vec3 movement = item.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
               .add(pull.multiply(1.0D, 0.2D, 1.0D));
            item.setDeltaMovement(movement);
            ((ServerChunkCache) level.getChunkSource()).broadcast(item, new ClientboundSetEntityMotionPacket(item));

            if (item.getBoundingBox().intersects(containerBounds.inflate(0.5D))
                  && HopperBlockEntity.addItem(entity, item)) {
               level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
               if (entity.isInventoryFull()) {
                  break;
               }
            }
         }
      }

      // Pull XP orbs into the block and store their value as persistent XP.
      for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class,
            containerBounds.inflate(ITEM_PULL_RADIUS))) {
         if (!orb.isAlive() || orb.getValue() <= 0
               || (long)entity.getStoredXp() + orb.getValue() > Integer.MAX_VALUE) {
            continue;
         }

         Vec3 offset = center.subtract(orb.position());
         double distance = offset.length();
         if (distance > ITEM_PULL_RADIUS) {
            continue;
         }

         Vec3 pull = offset.normalize().scale(Math.max(1.0D - distance / ITEM_PULL_RADIUS, 0.1D));
         Vec3 movement = orb.getDeltaMovement().multiply(0.8D, 1.0D, 0.8D)
            .add(pull.multiply(1.0D, 0.2D, 1.0D));
         orb.setDeltaMovement(movement);
         ((ServerChunkCache) level.getChunkSource()).broadcast(orb, new ClientboundSetEntityMotionPacket(orb));

         if (orb.getBoundingBox().intersects(containerBounds.inflate(0.5D))) {
            int value = orb.getValue();
            if (value > 0 && (long)entity.getStoredXp() + value <= Integer.MAX_VALUE) {
               entity.addStoredXp(value);
               orb.discard();
               level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);
            }
         }
      }
   }
}
