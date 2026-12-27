package nonamecrackers2.witherstormmod.common.item;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/** Binds a creature for the Wither Storm's long-range target manager. */
public final class AmuletItem extends Item {
   public static final String SELECTED_INDEX = "SelectedIndex";
   public static final String[] TRACKING = {"Blue", "Cyan", "Green", "White", "Red"};
   private static final String TRACK_TYPES = "TrackEntityTypes";
   private static final String TARGET_UUID = "TargetUUID";
   private static final String TARGET_TYPE = "TargetType";
   private static final String TARGET_NAME = "TargetName";
   private static final String LOCKED = "Locked";

   public AmuletItem(Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult interactLivingEntity(ItemStack stack, Player player,
         LivingEntity target, InteractionHand hand) {

      // A locked Amulet cannot be rebound.
      if (isLocked(stack)) {
         return InteractionResult.PASS;
      }

      if (target == player || !target.isAlive()) {
         return InteractionResult.PASS;
      }
      if (player.level().isClientSide) {
         return InteractionResult.SUCCESS;
      }

      CompoundTag data = getData(stack);
      boolean trackTypes = data.getBoolean(TRACK_TYPES);
      data.remove(TARGET_UUID);
      data.remove(TARGET_TYPE);
      data.putString(TARGET_NAME, target.getDisplayName().getString());

      if (trackTypes) {
         data.putString(TARGET_TYPE, BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
      } else {
         data.putUUID(TARGET_UUID, target.getUUID());
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
      player.displayClientMessage(Component.translatable(
         "message.witherstormmod.amulet.bound", target.getDisplayName()), true);
      return InteractionResult.CONSUME;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);

      // A locked Amulet cannot have its binding cleared.
      if (!level.isClientSide && !isLocked(stack)) {
         CompoundTag data = getData(stack);
         boolean trackTypes = data.getBoolean(TRACK_TYPES);
         data.remove(TARGET_UUID);
         data.remove(TARGET_TYPE);
         data.remove(TARGET_NAME);
         if (trackTypes) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
         } else {
            stack.remove(DataComponents.CUSTOM_DATA);
         }
         player.displayClientMessage(Component.translatable(
            "message.witherstormmod.amulet.cleared"), true);
      }
      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context,
         List<Component> tooltip, TooltipFlag flag) {
      CompoundTag data = getData(stack);

      if (isLocked(stack)) {
         tooltip.add(Component.translatable("description.amulet.locked"));
      } else if (data.getBoolean(TRACK_TYPES)) {
         String targetType = data.getString(TARGET_TYPE);
         tooltip.add(Component.translatable("description.witherstormmod.amulet.type_tracking",
            targetType.isEmpty() ? "—" : targetType));
      } else if (data.hasUUID(TARGET_UUID)) {
         String targetName = data.getString(TARGET_NAME);
         tooltip.add(Component.translatable("description.witherstormmod.amulet.bound",
            targetName.isEmpty() ? data.getUUID(TARGET_UUID).toString() : targetName));
      } else {
         tooltip.add(Component.translatable("description.witherstormmod.amulet.unbound"));
      }
      super.appendHoverText(stack, context, tooltip, flag);
   }

   private static CompoundTag getData(ItemStack stack) {
      CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
      return customData == null ? new CompoundTag() : customData.copyTag();
   }

   /**
    * Checks whether this Amulet is locked.
    */
   public static boolean isLocked(ItemStack stack) {
      return stack.getItem() instanceof AmuletItem
         && getData(stack).getBoolean(LOCKED);
   }

   /**
    * Locks an Amulet while preserving its existing target binding.
    */
   public static void setLocked(ItemStack stack) {
      CompoundTag data = getData(stack);
      data.putBoolean(LOCKED, true);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
   }

   public static boolean isBound(ItemStack stack) {
      if (stack.getItem() instanceof AmuletItem) {
         CompoundTag data = getData(stack);
         return data.hasUUID(TARGET_UUID) || !data.getString(TARGET_TYPE).isEmpty();
      }
      return false;
   }

   public static CompoundTag getBinding(ItemStack stack) {
      return getData(stack);
   }
}