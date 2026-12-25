package nonamecrackers2.witherstormmod.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** A spyglass that reads the Wither Storm. The server scans and writes the readings onto the stack. */
public class PhasometerItem extends SpyglassItem {
   public static final String UPGRADED = "IsUpgraded";
   private static final String[] ENTRIES = {"IsObstructed", "LookingAtPhase", "IsFormidibombable", "BowelsAccessible", "IsDistracted", "IsChasing", "UltimateTarget",
      "UltimateTargetDirection", "PhaseProgress"};

   public PhasometerItem(Properties properties) {
      super(properties);
   }

   public static CompoundTag data(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
   }

   private static void save(ItemStack stack, CompoundTag tag) {
      if (!tag.equals(data(stack))) stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   private static void clear(CompoundTag tag) {
      for (String entry : ENTRIES) tag.remove(entry);
   }

   private static void clear(ItemStack stack) {
      CompoundTag tag = data(stack);
      clear(tag);
      save(stack, tag);
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      clear(player.getItemInHand(hand));
      return super.use(level, player, hand);
   }

   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      clear(stack);
      return super.finishUsingItem(stack, level, entity);
   }

   @Override
   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
      if (level.isClientSide) return;
      Vec3 eye = entity.getEyePosition();
      Vec3 end = eye.add(entity.getViewVector(1.0F).scale(10000.0));
      EntityHitResult result = ProjectileUtil.getEntityHitResult(level, entity, eye, end, new AABB(eye, end).inflate(1.0),
         other -> !other.isSpectator() && other.isPickable(), 0.0F);
      CompoundTag tag = data(stack);
      clear(tag);
      net.minecraft.world.entity.Entity seen = result == null ? null : result.getEntity();
      // Looking at a head hitbox counts as looking at the Storm.
      if (seen instanceof net.neoforged.neoforge.entity.PartEntity<?> part) seen = part.getParent();
      if (seen instanceof WitherStormEntity storm
            && storm.getType() == WitherStormModEntityTypes.WITHER_STORM.get()) {
         // Only the first 150 blocks are checked for something in the way.
         Vec3 toStorm = storm.getEyePosition().subtract(eye);
         Vec3 limit = eye.add(toStorm.normalize().scale(Math.min(150.0, toStorm.length())));
         BlockHitResult blocked = level.clip(new ClipContext(eye, limit, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
         if (blocked.getType() == HitResult.Type.MISS) {
            read(tag, storm, tag.getBoolean(UPGRADED));
         } else if (level.getBlockState(blocked.getBlockPos()).canOcclude()) {
            tag.putBoolean("IsObstructed", true);
         }
      }
      save(stack, tag);
   }

   private static void read(CompoundTag tag, WitherStormEntity storm, boolean upgraded) {
      int phase = storm.getPhase();
      tag.putInt("LookingAtPhase", phase);
      if (phase == 5 && storm.getConsumedEntities() >= WitherStormEntity.getConsumptionAmountForPhase(5)) {
         tag.putBoolean("IsFormidibombable", true);
      }
      if (storm.isBeingTornApart()) tag.putBoolean("BowelsAccessible", true);
      if (storm.isDistracted()) tag.putBoolean("IsDistracted", true);
      if (storm.isUltimateTargetStationary()) tag.putBoolean("IsChasing", true);
      if (!upgraded) return;
      LivingEntity target = storm.getUltimateTarget();
      if (target != null) tag.putString("UltimateTarget", target.getDisplayName().getString());
      Vec3 pos = storm.getUltimateTargetPos();
      if (pos != null) {
         Vec3 way = new Vec3(pos.x, storm.getY(), pos.z).subtract(storm.position()).normalize();
         tag.putString("UltimateTargetDirection", Direction.getNearest(way.x, way.y, way.z).getName());
      }
      tag.putInt("PhaseProgress", storm.getPhaseProgressPercent());
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged;
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> text, TooltipFlag flag) {
      text.add(Component.translatable("description.phasometer.use").withStyle(ChatFormatting.DARK_GRAY));
      if (data(stack).getBoolean(UPGRADED)) {
         text.add(Component.translatable("description.phasometer.use.upgraded").withStyle(ChatFormatting.GOLD));
      }
   }
}
