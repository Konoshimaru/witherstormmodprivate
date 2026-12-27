package nonamecrackers2.witherstormmod.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import nonamecrackers2.witherstormmod.common.entity.WitherStormEntity;

/** Explosions near a beaming head count as hits on it. */
@EventBusSubscriber(modid = "witherstormmod")
public class HeadExplosionEvents {
   @SubscribeEvent
   public static void onUseItem(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start event) {
      var user = event.getEntity();
      if (user.level().isClientSide || !event.getItem().is(net.minecraft.world.item.Items.GOAT_HORN)) return;
      for (WitherStormEntity storm : user.level().getEntitiesOfClass(WitherStormEntity.class,
            user.getBoundingBox().inflate(128.0, 256.0, 128.0))) {
         storm.distractByHorn(user.getEyePosition());
      }
   }

   @SubscribeEvent
   public static void onDetonate(ExplosionEvent.Detonate event) {
      if (event.getLevel().isClientSide) return;
      Entity source = event.getExplosion().getDirectSourceEntity();
      if (source == null || source instanceof WitherStormEntity) return;
      for (WitherStormEntity storm : event.getLevel().getEntitiesOfClass(WitherStormEntity.class,
            source.getBoundingBox().inflate(100.0))) {
         // The Storm's own skulls never injure it.
         if (source instanceof Projectile projectile && projectile.getOwner() == storm) continue;
         if (source instanceof net.minecraft.world.entity.item.PrimedTnt
               && !(source instanceof nonamecrackers2.witherstormmod.common.entity.FormidibombEntity)) {
            storm.distractHeads(source.position());
         }
         storm.explosionNearHeads(event.getExplosion().center());
      }
   }
}
