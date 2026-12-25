package nonamecrackers2.witherstormmod.common.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import nonamecrackers2.witherstormmod.common.blockentity.FormidibombBlockEntity;
import nonamecrackers2.witherstormmod.common.config.WitherStormModConfig;
import nonamecrackers2.witherstormmod.common.entity.FormidibombEntity;

/** A crafted Formidibomb is live: its fuse runs in inventories and on the ground. */
public class FormidibombItem extends BlockItem {
   public FormidibombItem(Block block, Properties properties) {
      super(block, properties);
   }

   private static CompoundTag data(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
   }

   public static int getFuse(ItemStack stack) {
      return data(stack).getInt("Fuse");
   }

   public static int getStartFuse(ItemStack stack) {
      return data(stack).getInt("StartFuse");
   }

   public static void setFuse(ItemStack stack, int fuse, int startFuse) {
      CompoundTag tag = data(stack);
      tag.putInt("Fuse", fuse);
      tag.putInt("StartFuse", startFuse);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   @Override
   public void onCraftedBy(ItemStack stack, Level level, Player player) {
      int fuse = WitherStormModConfig.CRAFT_FUSE_TICKS.get();
      setFuse(stack, fuse, fuse);
   }

   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      if (!level.isClientSide) tickFuse(stack, level, entity, entity.blockPosition());
   }

   @Override
   public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
      if (!entity.level().isClientSide) {
         tickFuse(stack, entity.level(), null, entity.blockPosition());
         if (stack.isEmpty()) entity.discard();
      }
      return false;
   }

   private void tickFuse(ItemStack stack, Level level, @Nullable Entity holder, BlockPos pos) {
      int start = getStartFuse(stack);
      if (start <= 0) return;
      int fuse = getFuse(stack);
      if (WitherStormModConfig.FORMIDIBOMB_FUSE_ENABLED.get()) {
         fuse--;
         setFuse(stack, fuse, start);
      }
      if (WitherStormModConfig.FORMIDIBOMB_DROPS.get() && fuse > 0 && fuse <= start / WitherStormModConfig.FORMIDIBOMB_DROP_INTERVAL.get()) {
         LivingEntity owner = holder instanceof LivingEntity living ? living : null;
         FormidibombEntity bomb = new FormidibombEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, owner,
            getBlock().defaultBlockState());
         bomb.copyFuse(fuse, start);
         if (level.addFreshEntity(bomb)) {
            stack.shrink(1);
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      } else if (fuse <= 0) {
         stack.shrink(1);
         FormidibombEntity.explode(level, holder, 48 + level.random.nextInt(9), 3, pos.getX(), pos.getY(), pos.getZ());
      }
   }

   @Override
   protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
      if (level.getBlockEntity(pos) instanceof FormidibombBlockEntity bomb) {
         bomb.setFuse(getFuse(stack), getStartFuse(stack), player);
      }
      return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
   }

   @Override
   public boolean isBarVisible(ItemStack stack) {
      return getFuse(stack) > 0 && getFuse(stack) < getStartFuse(stack);
   }

   @Override
   public int getBarWidth(ItemStack stack) {
      return Math.round(13.0F * getFuse(stack) / Math.max(1, getStartFuse(stack)));
   }

   @Override
   public int getBarColor(ItemStack stack) {
      return getStartFuse(stack) / Math.max(1, getFuse(stack)) % 2 == 0 ? 12718080 : 10027161;
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> text, TooltipFlag flag) {
      super.appendHoverText(stack, context, text, flag);
      int fuse = getFuse(stack);
      if (getStartFuse(stack) > 0 && fuse < getStartFuse(stack)) {
         text.add(Component.translatable("description.formidibomb.fuse", fuse / 20)
            .withStyle(fuse / 10 % 2 == 0 ? ChatFormatting.RED : ChatFormatting.DARK_PURPLE));
      }
   }
}
