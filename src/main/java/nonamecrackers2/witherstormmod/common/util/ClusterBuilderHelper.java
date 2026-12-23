package nonamecrackers2.witherstormmod.common.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.entity.BlockClusterEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Builds the original 3x3x3 Phlegm gravestone payload used for preserved Storm drops. */
public final class ClusterBuilderHelper {
   private static final int PHLEGM_SLOTS = 25;
   private static final int MAX_PAYLOAD_BLOCKS = 27;

   private ClusterBuilderHelper() {
   }

   public static BlockClusterEntity buildPhlegmClusterWithItems(Level level, RandomSource random,
         List<ItemStack> items, Component customName, int experience) {
      List<NonNullList<ItemStack>> inventories = new ArrayList<>();
      NonNullList<ItemStack> current = NonNullList.withSize(PHLEGM_SLOTS, ItemStack.EMPTY);
      int currentSlot = 0;

      for (ItemStack stack : items) {
         if (stack.isEmpty()) {
            continue;
         }

         if (currentSlot >= PHLEGM_SLOTS) {
            inventories.add(current);
            current = NonNullList.withSize(PHLEGM_SLOTS, ItemStack.EMPTY);
            currentSlot -= PHLEGM_SLOTS;
         }

         current.set(currentSlot, stack.copy());
         currentSlot += random.nextInt(1, 4);
      }

      boolean currentHasItems = current.stream().anyMatch(stack -> !stack.isEmpty());
      if (currentHasItems || inventories.isEmpty()) {
         inventories.add(current);
      }
      if (experience > 0 && inventories.isEmpty()) {
         inventories.add(NonNullList.withSize(PHLEGM_SLOTS, ItemStack.EMPTY));
      }
      if (inventories.isEmpty() || inventories.size() > MAX_PAYLOAD_BLOCKS) {
         return null;
      }

      List<BlockPos> availablePositions = new ArrayList<>(MAX_PAYLOAD_BLOCKS);
      for (int x = -1; x <= 1; x++) {
         for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
               availablePositions.add(new BlockPos(x, y, z));
            }
         }
      }

      Map<BlockPos, BlockState> blocks = new HashMap<>();
      Map<BlockPos, CompoundTag> blockEntityData = new HashMap<>();
      int baseExperience = experience / inventories.size();
      int remainder = experience % inventories.size();

      for (int i = 0; i < inventories.size(); i++) {
         int index = random.nextInt(availablePositions.size());
         BlockPos relativePos = availablePositions.remove(index);
         blocks.put(relativePos, WitherStormModBlocks.WITHERED_PHLEGM_BLOCK.get().defaultBlockState());

         CompoundTag data = new CompoundTag();
         ContainerHelper.saveAllItems(data, inventories.get(i), level.registryAccess());
         data.putInt("StoredXp", baseExperience + (i < remainder ? 1 : 0));
         if (customName != null) {
            data.putString("PhlegmClusterName", customName.getString());
         }
         blockEntityData.put(relativePos, data);
      }

      for (BlockPos relativePos : availablePositions) {
         if (random.nextFloat() > 0.6F) {
            int weighted = random.nextInt(24);
            BlockState chewed = weighted < 10
               ? WitherStormModBlocks.TAINTED_FLESH_BLOCK.get().defaultBlockState()
               : weighted < 20
                  ? WitherStormModBlocks.INFECTED_FLESH_BLOCK.get().defaultBlockState()
                  : weighted < 22
                     ? WitherStormModBlocks.TAINTED_ZOMBIE_LYING.get().defaultBlockState()
                     : WitherStormModBlocks.TAINTED_BONE_PILE.get().defaultBlockState();
            blocks.put(relativePos, chewed);
         }
      }

      BlockClusterEntity cluster = WitherStormModEntityTypes.BLOCK_CLUSTER.get().create(level);
      if (cluster == null) {
         return null;
      }
      cluster.populatePhlegmPayload(blocks, blockEntityData);
      return cluster;
   }
}
