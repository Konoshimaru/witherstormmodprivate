package nonamecrackers2.witherstormmod.common.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.IShearable;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import nonamecrackers2.witherstormmod.common.init.WitherStormModEntityTypes;

/** Sickened Cow variant with the original mooshroom stew and shearing interactions. */
public class SickenedMushroomCow extends SickenedCow implements IShearable {
   public SickenedMushroomCow(EntityType<? extends SickenedMushroomCow> type, Level level) {
      super(type, level);
   }

   public static AttributeSupplier.Builder createSickenedAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.3D)
         .add(Attributes.MAX_HEALTH, 26.0D);
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack held = player.getItemInHand(hand);
      if (held.is(Items.BOWL) && !this.isBaby()) {
         ItemStack stew = new ItemStack(Items.SUSPICIOUS_STEW);
         stew.set(DataComponents.SUSPICIOUS_STEW_EFFECTS,
            new SuspiciousStewEffects(List.of(
               new SuspiciousStewEffects.Entry(net.minecraft.world.effect.MobEffects.WITHER,
                  160 + this.getRandom().nextInt(60)))));
         player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, stew, false));
         return InteractionResult.sidedSuccess(this.level().isClientSide);
      }
      return super.mobInteract(player, hand);
   }

   @Override
   public boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
      return this.isAlive();
   }

   @Override
   public List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
      if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
         SoundSource source = player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS;
         level.playSound(null, this.blockPosition(), SoundEvents.MOOSHROOM_SHEAR, source, 1.0F, 1.0F);
         serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(0.5D), this.getZ(),
            1, 0.0D, 0.0D, 0.0D, 0.0D);

         SickenedCow cow = WitherStormModEntityTypes.SICKENED_COW.get().create(level);
         if (cow != null) {
            cow.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
            cow.setHealth(Math.min(this.getHealth(), cow.getMaxHealth()));
            cow.setCustomName(this.getCustomName());
            cow.setCustomNameVisible(this.isCustomNameVisible());
            cow.setInvulnerable(this.isInvulnerable());
            cow.setNoGravity(this.isNoGravity());
            cow.setSilent(this.isSilent());
            cow.setNoAi(this.isNoAi());
            cow.setAge(this.getAge());
            cow.setYBodyRot(this.getYBodyRot());
            cow.setYHeadRot(this.getYHeadRot());
            if (this.isPersistenceRequired()) {
               cow.setPersistenceRequired();
            }
            serverLevel.addFreshEntity(cow);
         }
         this.discard();
      }
      ItemStack mushroom = new ItemStack(WitherStormModBlocks.TAINTED_MUSHROOM.get().asItem());
      return List.of(mushroom.copy(), mushroom.copy(), mushroom);
   }
}
