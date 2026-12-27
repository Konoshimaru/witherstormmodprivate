package nonamecrackers2.witherstormmod.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** Hold to charge; the next hit spends the charge as an explosion. */
public class FormidiBladeItem extends SwordItem {
   public FormidiBladeItem(Properties properties) {
      super(CommandToolTier.FORMIDI_BLADE, CommandToolTier.properties(properties)
         .attributes(SwordItem.createAttributes(CommandToolTier.FORMIDI_BLADE, 3, -3.7F)));
   }

   private static CompoundTag data(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
   }

   public static void write(ItemStack stack, float power, boolean charged) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
         tag.putFloat("Power", power);
         tag.putBoolean("IsCharged", charged);
      });
   }

   public static float storedPower(ItemStack stack) {
      return data(stack).getFloat("Power");
   }

   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      if (level.isClientSide) return;
      CompoundTag tag = data(stack);
      if (tag.contains("IsCharged") && !tag.getBoolean("IsCharged") && tag.contains("Power")) {
         float power = tag.getFloat("Power");
         CustomData.update(DataComponents.CUSTOM_DATA, stack, next -> {
            if (power > 0.2F) next.putFloat("Power", power - 0.2F);
            else next.remove("Power");
         });
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!player.getCooldowns().isOnCooldown(this) && storedPower(stack) < 1.0F) {
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(stack);
      }
      return InteractionResultHolder.fail(stack);
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

   @Override
   public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
      if (!level.isClientSide) write(stack, Math.min(1.0F, entity.getTicksUsingItem() / 40.0F), true);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> text, TooltipFlag flag) {
      text.add(Component.translatable("item.witherstormmod.formidi_blade.author").withStyle(ChatFormatting.DARK_GRAY));
      text.add(Component.translatable("item.witherstormmod.formidi_blade.use").withStyle(ChatFormatting.DARK_GRAY));
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged;
   }
}
