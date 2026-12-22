package nonamecrackers2.witherstormmod.common.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class WitherStormModItemTags {
   public static final TagKey<Item> MOB_STATUES = tag("mob_statues");
   public static final TagKey<Item> BEACONS = tag("beacons");

   private static TagKey<Item> tag(String name) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   private WitherStormModItemTags() {
   }
}
