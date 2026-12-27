package nonamecrackers2.witherstormmod.common.entity.goal.symbiont;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Armour tables from the original EquipmentHelper. */
final class SymbiontSummonEquipment {
   private record Choice(Item item, int weight) { }

   private static Choice[] armour(Item leather, Item chain, Item gold, Item iron, Item diamond, Item turtle, int[] extra) {
      java.util.List<Choice> list = new java.util.ArrayList<>(java.util.List.of(
         new Choice(Items.AIR, 15), new Choice(leather, 25), new Choice(chain, 20), new Choice(gold, 15),
         new Choice(iron, 10), new Choice(diamond, 5)));
      if (turtle != null) list.add(new Choice(turtle, 1));
      if (extra != null) {
         Item[] items = {leather, chain, gold, iron, diamond};
         for (int i = 0; i < items.length; i++) list.add(new Choice(items[i], extra[i]));
      }
      return list.toArray(Choice[]::new);
   }

   private static Choice[] helmets(boolean advanced) {
      return armour(Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET, Items.GOLDEN_HELMET, Items.IRON_HELMET,
         Items.DIAMOND_HELMET, Items.TURTLE_HELMET, advanced ? new int[] {5, 10, 15, 20, 10} : null);
   }

   static void apply(Mob mob, DifficultyInstance difficulty, boolean advanced) {
      RandomSource random = mob.getRandom();
      // The original really does draw the normal chest and leg slots from the helmet table.
      equip(mob, EquipmentSlot.HEAD, helmets(advanced), difficulty);
      equip(mob, EquipmentSlot.CHEST, advanced ? armour(Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE,
         Items.GOLDEN_CHESTPLATE, Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, null,
         new int[] {5, 10, 15, 20, 10}) : helmets(false), difficulty);
      equip(mob, EquipmentSlot.LEGS, advanced ? armour(Items.LEATHER_LEGGINGS, Items.CHAINMAIL_LEGGINGS,
         Items.GOLDEN_LEGGINGS, Items.IRON_LEGGINGS, Items.DIAMOND_LEGGINGS, null,
         new int[] {5, 10, 15, 20, 10}) : helmets(false), difficulty);
      equip(mob, EquipmentSlot.FEET, armour(Items.LEATHER_BOOTS, Items.CHAINMAIL_BOOTS, Items.GOLDEN_BOOTS,
         Items.IRON_BOOTS, Items.DIAMOND_BOOTS, null, advanced ? new int[] {5, 15, 10, 20, 10} : null), difficulty);
   }

   private static void equip(Mob mob, EquipmentSlot slot, Choice[] choices, DifficultyInstance difficulty) {
      if (mob.hasItemInSlot(slot)) return;
      RandomSource random = mob.getRandom();
      int total = 0;
      for (Choice choice : choices) total += choice.weight();
      int roll = random.nextInt(total);
      for (Choice choice : choices) {
         roll -= choice.weight();
         if (roll >= 0) continue;
         ItemStack stack = new ItemStack(choice.item());
         if (!stack.isEmpty()) {
            int level = (int) (5.0F + difficulty.getSpecialMultiplier() * random.nextInt(40));
            var registry = mob.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            stack = EnchantmentHelper.enchantItem(random, stack, level, mob.registryAccess(),
               registry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE));
         }
         mob.setItemSlot(slot, stack);
         return;
      }
   }
}
