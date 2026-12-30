package nonamecrackers2.witherstormmod.common.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class WitherStormModBlockTags {
   public static final TagKey<Block> WITHERED_BEACON_BASE = tag("withered_beacon_base");
   public static final TagKey<Block> AQUA_SUPPORT_BASE = tag("aqua_support_base");
   public static final TagKey<Block> GREEN_SUPPORT_BASE = tag("green_support_base");
   public static final TagKey<Block> GRAY_SUPPORT_BASE = tag("gray_support_base");
   public static final TagKey<Block> RED_SUPPORT_BASE = tag("red_support_base");
   public static final TagKey<Block> MOB_STATUES = tag("mob_statues");
   public static final TagKey<Block> BEACONS = tag("beacons");
   public static final TagKey<Block> TAINTED_BLOCKS = tag("tainted_blocks");
   public static final TagKey<Block> WITHER_STORM_BLOCK_BLACKLIST = tag("wither_storm_block_blacklist");
   public static final TagKey<Block> SMALL_CLUSTER_BLACKLIST = tag("wither_storm_small_cluster_blacklist");

   private static TagKey<Block> tag(String name) {
      return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("witherstormmod", name));
   }

   private WitherStormModBlockTags() {
   }
}
