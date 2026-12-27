package nonamecrackers2.witherstormmod.common.item;

import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;

import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

/** The original WitherStormModItemTier. None of these wear out. */
public enum CommandToolTier implements Tier {
   WOOD_CMD(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3.5F, 3.75F, 32, () -> Ingredient.of(ItemTags.PLANKS)),
   STONE_CMD(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 16.0F, 5.25F, 5, () -> Ingredient.of(ItemTags.STONE_TOOL_MATERIALS)),
   IRON_CMD(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8.0F, 6.5F, 10, () -> Ingredient.of(Items.IRON_INGOT)),
   GOLD_CMD(BlockTags.INCORRECT_FOR_STONE_TOOL, 32.0F, 2.5F, 64, () -> Ingredient.of(Items.GOLD_INGOT)),
   COMMAND_BLOCK(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 14.0F, 6.0F, 15, () -> Ingredient.of(Items.DIAMOND)),
   EYE_OF_THE_STORM(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 12.0F, 7.5F, 25, () -> Ingredient.of(WitherStormModBlocks.TAINTED_DUST.get().asItem())),
   FORMIDI_BLADE(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 12.0F, 6.0F, 15, () -> Ingredient.of(WitherStormModItems.FORMIDIBOMB.get()));

   private final TagKey<Block> incorrect;
   private final float speed;
   private final float damage;
   private final int enchantability;
   private final Supplier<Ingredient> repair;

   CommandToolTier(TagKey<Block> incorrect, float speed, float damage, int enchantability, Supplier<Ingredient> repair) {
      this.incorrect = incorrect;
      this.speed = speed;
      this.damage = damage;
      this.enchantability = enchantability;
      this.repair = repair;
   }

   /** Unbreakable, but the maximum durability component still has to be positive. */
   public static Item.Properties properties(Item.Properties base) {
      return base.component(DataComponents.UNBREAKABLE, new Unbreakable(false));
   }

   @Override
   public int getUses() { return 2031; }
   @Override
   public float getSpeed() { return speed; }
   @Override
   public float getAttackDamageBonus() { return damage; }
   @Override
   public TagKey<Block> getIncorrectBlocksForDrops() { return incorrect; }
   @Override
   public int getEnchantmentValue() { return enchantability; }
   @Override
   public Ingredient getRepairIngredient() { return repair.get(); }
}
