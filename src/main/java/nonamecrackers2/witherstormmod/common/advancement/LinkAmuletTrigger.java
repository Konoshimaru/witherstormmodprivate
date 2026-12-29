package nonamecrackers2.witherstormmod.common.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/** Fires when an entity is bound to the Amulet, with the number of different entities now linked. */
public final class LinkAmuletTrigger extends SimpleCriterionTrigger<LinkAmuletTrigger.Instance> {
   @Override
   public Codec<Instance> codec() {
      return Instance.CODEC;
   }

   public void trigger(ServerPlayer player, int totalLinked) {
      trigger(player, instance -> instance.totalLinked().matches(totalLinked));
   }

   public record Instance(Optional<ContextAwarePredicate> player, MinMaxBounds.Ints totalLinked)
         implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<Instance> CODEC = RecordCodecBuilder.create(builder -> builder.group(
         EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
         MinMaxBounds.Ints.CODEC.optionalFieldOf("total_linked", MinMaxBounds.Ints.ANY).forGetter(Instance::totalLinked))
         .apply(builder, Instance::new));
   }
}
