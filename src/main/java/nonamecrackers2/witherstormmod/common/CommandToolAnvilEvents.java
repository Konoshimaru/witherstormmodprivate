package nonamecrackers2.witherstormmod.common;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

@EventBusSubscriber(modid = "witherstormmod")
public final class CommandToolAnvilEvents {
   private CommandToolAnvilEvents() { }
   public static Optional<Item> result(Item tool) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(tool);
      if (!id.getNamespace().equals("minecraft")) return Optional.empty();
      String[] parts = id.getPath().split("_", 2);
      if (parts.length != 2 || !parts[1].matches("sword|pickaxe|axe|shovel|hoe")) return Optional.empty();
      String prefix = switch (parts[0]) {
         case "diamond" -> "";
         case "golden" -> "gold_";
         case "wooden", "stone", "iron" -> parts[0] + "_";
         default -> null;
      };
      if (prefix == null) return Optional.empty();
      return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(
         "witherstormmod", prefix + "command_block_" + parts[1]));
   }
   @SubscribeEvent
   public static void onAnvil(AnvilUpdateEvent event) {
      ItemStack left = event.getLeft();
      ItemStack right = event.getRight();
      if (!right.is(WitherStormModItems.COMMAND_BLOCK_BOOK.get())) return;
      result(left.getItem()).ifPresent(item -> {
         ItemStack output = new ItemStack(item);
         ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(left));
         for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(right).entrySet()) enchantments.set(entry.getKey(), entry.getIntValue());
         EnchantmentHelper.setEnchantments(output, enchantments.toImmutable());
         event.setOutput(output);
         event.setCost(1);
         event.setMaterialCost(1);
      });
   }
}
