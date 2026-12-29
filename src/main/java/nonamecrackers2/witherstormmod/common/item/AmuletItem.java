package nonamecrackers2.witherstormmod.common.item;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModSoundEvents;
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

public final class AmuletItem extends Item {
   public static final String SELECTED_INDEX = "SelectedIndex";
   public static final String[] TRACKING = {"TrackingBlue", "TrackingAqua", "TrackingGreen", "TrackingGray", "TrackingRed"};
   private static final String TRACK_TYPES = "TrackEntityTypes";
   private static final String LOCKED = "Locked";
   private static final ChatFormatting[] COLOURS = {ChatFormatting.BLUE, ChatFormatting.AQUA,
      ChatFormatting.GREEN, ChatFormatting.GRAY, ChatFormatting.RED};

   public AmuletItem(Properties properties) { super(properties); }

   @Override
   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
      CompoundTag data = getData(stack);
      boolean migrated = migrateLegacyKeys(data);
      CompoundTag before = data.copy();
      if (data.getInt(SELECTED_INDEX) <= 0) data.putInt(SELECTED_INDEX, 1);
      Entity nearest = null;
      for (Entity other : server.getAllEntities()) {
         if (other instanceof WitherStormEntity storm && !storm.isSegmentEntity()
               && (nearest == null || storm.distanceToSqr(player) < nearest.distanceToSqr(player))) nearest = storm;
      }
      if (nearest != null) {
         data.putString(TRACKING[0] + "Type", BuiltInRegistries.ENTITY_TYPE.getKey(nearest.getType()).toString());
         data.putUUID(TRACKING[0], nearest.getUUID());
      }
      record(data, TRACKING[0], player, nearest);
      for (int i = 1; i < TRACKING.length; i++) {
         String id = TRACKING[i];
         Entity target = null;
         if (data.getBoolean(TRACK_TYPES) && data.contains(id + "Type")) {
            String type = data.getString(id + "Type");
            double best = Double.MAX_VALUE;
            for (Entity other : server.getEntities(player, player.getBoundingBox().inflate(500.0D),
                  candidate -> BuiltInRegistries.ENTITY_TYPE.getKey(candidate.getType()).toString().equals(type))) {
               if (other.distanceToSqr(player) < best) { best = other.distanceToSqr(player); target = other; }
            }
         } else if (data.hasUUID(id)) target = server.getEntity(data.getUUID(id));
         record(data, id, player, target);
      }
      if (migrated || !data.equals(before)) stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
   }

   private static void record(CompoundTag data, String id, Player player, Entity target) {
      if (target == null) { data.putInt(id + "Dist", -1); return; }
      data.putInt(id + "Dist", (int) player.distanceTo(target));
      data.putString(id + "Name", target.getDisplayName().getString());
      data.put(id + "Pos", NbtUtils.writeBlockPos(target.blockPosition()));
   }

   @Override
   public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
      if (player.isShiftKeyDown() || isLocked(stack) || !target.isAlive() || target instanceof WitherStormEntity
            || !(target instanceof Mob || target instanceof Player)) return InteractionResult.PASS;
      ItemStack held = player.getItemInHand(hand);
      CompoundTag data = getData(held);
      migrateLegacyKeys(data);
      int index = Math.max(1, data.getInt(SELECTED_INDEX));
      if (index >= TRACKING.length) return InteractionResult.PASS;
      if (player.level().isClientSide) return InteractionResult.SUCCESS;
      String id = TRACKING[index];
      if (data.hasUUID(id) && data.getUUID(id).equals(target.getUUID())) {
         for (String suffix : new String[] {"", "Type", "Name", "Pos"}) data.remove(id + suffix);
         data.putInt(id + "Dist", -1);
         player.playNotifySound(WitherStormModSoundEvents.AMULET_UNBIND.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      } else {
         data.putUUID(id, target.getUUID());
         data.putString(id + "Type", BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
         record(data, id, player, target);
         player.playNotifySound(WitherStormModSoundEvents.AMULET_BIND.get(), SoundSource.PLAYERS, 1.0F, 0.0F);
         Set<UUID> linked = new HashSet<>();
         for (int i = 1; i < TRACKING.length; i++) if (data.hasUUID(TRACKING[i])) linked.add(data.getUUID(TRACKING[i]));
         if (player instanceof ServerPlayer serverPlayer) {
            nonamecrackers2.witherstormmod.common.init.WitherStormModTriggers.LINK_AMULET.get()
               .trigger(serverPlayer, linked.size());
         }
      }
      held.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
      return InteractionResult.CONSUME;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide && player.isShiftKeyDown()) {
         CompoundTag data = getData(stack);
         migrateLegacyKeys(data);
         int next = data.getInt(SELECTED_INDEX) + 1;
         data.putInt(SELECTED_INDEX, next < TRACKING.length ? Math.max(1, next) : 1);
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
         player.playNotifySound(WitherStormModSoundEvents.AMULET_SWAPS.get(), SoundSource.PLAYERS, 1.0F, 2.0F);
      }
      return InteractionResultHolder.pass(stack);
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return slotChanged; }

   @Override
   public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
      return newStack.getItem() != oldStack.getItem();
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      CompoundTag data = getData(stack);
      migrateLegacyKeys(data);
      if (nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.SPEC.isLoaded()
            && nonamecrackers2.witherstormmod.common.config.WitherStormModConfig.AMULET_OVERRIDE.get()) {
         tooltip.add(Component.translatable("description.amulet.mainUse").withStyle(ChatFormatting.DARK_GRAY));
      }
      tooltip.add(Component.translatable("description.amulet.trackingDesc").withStyle(ChatFormatting.DARK_GRAY));
      tooltip.add(Component.translatable("description.amulet.swap").withStyle(ChatFormatting.DARK_GRAY));
      if (!isLocked(stack)) tooltip.add(Component.translatable("description.amulet.bind").withStyle(ChatFormatting.DARK_GRAY));
      for (int i = 0; i < TRACKING.length; i++) {
         String id = TRACKING[i];
         String name = data.contains(id + "Name") ? data.getString(id + "Name") : i == 0 ? "No Nearby Wither Storm" : "Empty";
         String distance = data.contains(id + "Dist") && data.getInt(id + "Dist") >= 0
            ? String.valueOf(data.getInt(id + "Dist")) : data.contains(id + "Name") ? "Could not find nearby" : "";
         tooltip.add(Component.translatable("description.amulet.tracking", name, distance).withStyle(COLOURS[i]));
      }
      if (isLocked(stack)) tooltip.add(Component.translatable("description.amulet.locked").withStyle(ChatFormatting.YELLOW));
      if (data.getBoolean(TRACK_TYPES)) tooltip.add(Component.translatable("description.amulet.tracksEntityTypes").withStyle(ChatFormatting.GOLD));
      super.appendHoverText(stack, context, tooltip, flag);
   }

   private static CompoundTag getData(ItemStack stack) {
      CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
      return customData == null ? new CompoundTag() : customData.copyTag();
   }
   public static boolean isLocked(ItemStack stack) { return stack.getItem() instanceof AmuletItem && getData(stack).getBoolean(LOCKED); }
   public static void setLocked(ItemStack stack) { CompoundTag data=getData(stack); data.putBoolean(LOCKED,true); stack.set(DataComponents.CUSTOM_DATA,CustomData.of(data)); }
   public static boolean isBound(ItemStack stack) {
      if (!(stack.getItem() instanceof AmuletItem)) return false;
      CompoundTag data = getData(stack);
      migrateLegacyKeys(data);
      String id = TRACKING[Math.max(1, Math.min(4, data.getInt(SELECTED_INDEX)))];
      return data.getBoolean(TRACK_TYPES) ? !data.getString(id + "Type").isEmpty() : data.hasUUID(id);
   }

   public static CompoundTag getBinding(ItemStack stack) {
      CompoundTag data = getData(stack);
      migrateLegacyKeys(data);
      return data;
   }

   /** Migrate bindings written by the first 0.0.184 patch to the original NBT keys. */
   private static boolean migrateLegacyKeys(CompoundTag data) {
      String[] oldKeys = {"Blue", "Cyan", "Green", "White", "Red"};
      boolean changed = false;
      for (int i = 0; i < oldKeys.length; i++) {
         String old = oldKeys[i];
         String current = TRACKING[i];
         for (String suffix : new String[] {"", "Type", "Name", "Pos", "Dist"}) {
            String from = old + suffix;
            String to = current + suffix;
            if (data.contains(from)) {
               if (!data.contains(to)) data.put(to, data.get(from).copy());
               data.remove(from);
               changed = true;
            }
         }
      }
      return changed;
   }
}
