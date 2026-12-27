package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpyglassItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WitherStormModItems {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("witherstormmod");
   public static final DeferredItem<Item> WITHERED_BONE = ITEMS.registerSimpleItem("withered_bone", new Item.Properties().rarity(Rarity.UNCOMMON));
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_FLESH_BLOCK); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.INFECTED_FLESH_BLOCK); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.HARDENED_FLESH_BLOCK); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STONE_STAIRS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STONE_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STONE_BUTTON); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STONE_PRESSURE_PLATE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_COBBLESTONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_COBBLESTONE_STAIRS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_COBBLESTONE_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_COBBLESTONE_WALL); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SAND); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_DIRT); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SANDSTONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SANDSTONE_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SANDSTONE_STAIRS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SANDSTONE_WALL); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_CUT_SANDSTONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_CUT_SANDSTONE_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_CHISELED_SANDSTONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_STAIRS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_WALL); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_GLASS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_PLANKS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.STRIPPED_TAINTED_LOG); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.STRIPPED_TAINTED_WOOD); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_LEAVES); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_DOOR); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_TRAPDOOR); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_BUTTON); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_PRESSURE_PLATE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_STAIRS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SLAB); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_FENCE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_FENCE_GATE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_GLASS_PANE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_LOG); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_WOOD); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_MUSHROOM); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_PUMPKIN); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_CARVED_PUMPKIN); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_JACK_O_LANTERN); }
   public static final DeferredItem<StandingAndWallBlockItem> TAINTED_TORCH = ITEMS.register("tainted_torch",
      () -> new StandingAndWallBlockItem(WitherStormModBlocks.TAINTED_TORCH.get(), WitherStormModBlocks.TAINTED_WALL_TORCH.get(), new Item.Properties(), Direction.DOWN));
   private static final FoodProperties WITHERED_FLESH_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(0.1F).effect(() -> new MobEffectInstance(MobEffects.HUNGER, 800, 0), 0.8F).effect(() -> new MobEffectInstance(MobEffects.WITHER, 400, 0), 1.0F).build();
   private static final FoodProperties WITHERED_SPIDER_EYE_FOOD = new FoodProperties.Builder().nutrition(2).saturationModifier(0.8F).effect(() -> new MobEffectInstance(MobEffects.POISON, 200, 0), 1.0F).effect(() -> new MobEffectInstance(MobEffects.WITHER, 400, 0), 1.0F).build();
   private static final FoodProperties GOLDEN_APPLE_STEW_FOOD = new FoodProperties.Builder().nutrition(5).saturationModifier(1.0F).effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2600, 0), 1.0F).effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 0), 1.0F).alwaysEdible().usingConvertsTo(Items.BOWL).build();
   public static final DeferredItem<Item> WITHERED_FLESH = ITEMS.registerSimpleItem("withered_flesh",
      new Item.Properties().food(WITHERED_FLESH_FOOD).rarity(Rarity.UNCOMMON));
   public static final DeferredItem<Item> WITHERED_SPIDER_EYE = ITEMS.registerSimpleItem("withered_spider_eye",
      new Item.Properties().food(WITHERED_SPIDER_EYE_FOOD).rarity(Rarity.UNCOMMON));
   // Curing sickness comes back when the infection system is ported.
   public static final DeferredItem<Item> GOLDEN_APPLE_STEW = ITEMS.registerSimpleItem("golden_apple_stew",
      new Item.Properties().food(GOLDEN_APPLE_STEW_FOOD).rarity(Rarity.RARE).stacksTo(1));
   public static final DeferredItem<Item> WITHERED_NETHER_STAR = ITEMS.registerSimpleItem("withered_nether_star",
      new Item.Properties().rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true).fireResistant());
   public static final DeferredItem<Item> COMMAND_BLOCK_BOOK = ITEMS.registerSimpleItem("command_block_book",
      new Item.Properties().rarity(Rarity.RARE).stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true).fireResistant());
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_ZOMBIE_SPAWN_EGG = ITEMS.register("sickened_zombie_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_ZOMBIE, 4808027, 10648470, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_SKELETON_SPAWN_EGG = ITEMS.register("sickened_skeleton_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_SKELETON, 13606575, 3612758, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_SPIDER_SPAWN_EGG = ITEMS.register("sickened_spider_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_SPIDER, 2827051, 16056399, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_CREEPER_SPAWN_EGG = ITEMS.register("sickened_creeper_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_CREEPER, 9851315, 3278099, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_COW_SPAWN_EGG = ITEMS.register("sickened_cow_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_COW, 3613496, 10066329, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_PIG_SPAWN_EGG = ITEMS.register("sickened_pig_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_PIG, 6706811, 5786734, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_CHICKEN_SPAWN_EGG = ITEMS.register("sickened_chicken_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_CHICKEN, 5977232, 5570648, new Item.Properties()));
   public static final DeferredItem<net.minecraft.world.item.BlockItem> SUPER_TNT = ITEMS.register("super_tnt",
      () -> new net.minecraft.world.item.BlockItem(WitherStormModBlocks.SUPER_TNT.get(), new Item.Properties().rarity(Rarity.RARE)));

   // Remaining non-Storm block items.
   public static final DeferredItem<net.minecraft.world.item.BlockItem> FORMIDIBOMB = ITEMS.register("formidibomb",
      () -> new nonamecrackers2.witherstormmod.common.item.FormidibombItem(WitherStormModBlocks.FORMIDIBOMB.get(),
         new Item.Properties().stacksTo(1)));
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.SUPER_BEACON); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.SUPER_SUPPORT_BEACON); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.FIREWORK_BUNDLE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_ZOMBIE_SITTING); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_ZOMBIE_WALL); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_ZOMBIE_LYING); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_BONE_PILE); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SKELETON_WALL); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_SKULL_CEILING); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_FLESH_VEINS); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.WITHERED_PHLEGM_BLOCK); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_DUST_BLOCK); }
   static { ITEMS.registerSimpleBlockItem(WitherStormModBlocks.TAINTED_DUST); }
   public static final DeferredItem<SignItem> TAINTED_SIGN = ITEMS.register("tainted_sign",
      () -> new SignItem(new Item.Properties(), WitherStormModBlocks.TAINTED_SIGN.get(), WitherStormModBlocks.TAINTED_WALL_SIGN.get()));
   public static final DeferredItem<HangingSignItem> TAINTED_HANGING_SIGN = ITEMS.register("tainted_hanging_sign",
      () -> new HangingSignItem(WitherStormModBlocks.TAINTED_HANGING_SIGN.get(), WitherStormModBlocks.TAINTED_WALL_HANGING_SIGN.get(), new Item.Properties()));

   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_VILLAGER_SPAWN_EGG = ITEMS.register("sickened_villager_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_VILLAGER, 7230309, 12163979, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_PHANTOM_SPAWN_EGG = ITEMS.register("sickened_phantom_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_PHANTOM, 3689333, 10190294, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_PARROT_SPAWN_EGG = ITEMS.register("sickened_parrot_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_PARROT, 6109247, 11950710, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_WOLF_SPAWN_EGG = ITEMS.register("sickened_wolf_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_WOLF, 5196373, 10656680, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_CAT_SPAWN_EGG = ITEMS.register("sickened_cat_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_CAT, 5719135, 11898556, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_MUSHROOM_COW_SPAWN_EGG = ITEMS.register("sickened_mushroom_cow_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_MUSHROOM_COW, 7090507, 14068151, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_BEE_SPAWN_EGG = ITEMS.register("sickened_bee_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_BEE, 5718814, 13019210, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_PILLAGER_SPAWN_EGG = ITEMS.register("sickened_pillager_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_PILLAGER, 4539473, 10127263, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_VINDICATOR_SPAWN_EGG = ITEMS.register("sickened_vindicator_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_VINDICATOR, 5324877, 11770530, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_IRON_GOLEM_SPAWN_EGG = ITEMS.register("sickened_iron_golem_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_IRON_GOLEM, 6580844, 11511719, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> SICKENED_SNOW_GOLEM_SPAWN_EGG = ITEMS.register("sickened_snow_golem_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.SICKENED_SNOW_GOLEM, 6516613, 12700630, new Item.Properties()));
   public static final DeferredItem<DeferredSpawnEggItem> WITHERED_SYMBIONT_SPAWN_EGG = ITEMS.register("withered_symbiont_spawn_egg",
      () -> new DeferredSpawnEggItem(WitherStormModEntityTypes.WITHERED_SYMBIONT, 0x4B2338, 0xD6B8C5, new Item.Properties()));

// Original utility and command-block equipment item IDs. Custom item interactions and tool attributes remain to be ported.
   public static final DeferredItem<nonamecrackers2.witherstormmod.common.item.AmuletItem> AMULET =
      ITEMS.register("amulet", () -> new nonamecrackers2.witherstormmod.common.item.AmuletItem(
         new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
   public static final DeferredItem<Item> EYE_OF_THE_STORM = ITEMS.register("eye_of_the_storm", () -> new nonamecrackers2.witherstormmod.common.item.EyeOfTheStormItem(new Item.Properties().rarity(Rarity.EPIC)));
   public static final DeferredItem<Item> FORMIDI_BLADE = ITEMS.register("formidi_blade",
      () -> new nonamecrackers2.witherstormmod.common.item.FormidiBladeItem(new Item.Properties().rarity(Rarity.EPIC)));
   public static final DeferredItem<SpyglassItem> PHASOMETER = ITEMS.register("phasometer", () -> new nonamecrackers2.witherstormmod.common.item.PhasometerItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
   public static final DeferredItem<Item> COMMAND_BLOCK_SWORD = ITEMS.register("command_block_sword", () -> new net.minecraft.world.item.SwordItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.SwordItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK, 3, -2.4F))));
   public static final DeferredItem<Item> COMMAND_BLOCK_PICKAXE = ITEMS.register("command_block_pickaxe", () -> new net.minecraft.world.item.PickaxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK, 1.0F, -2.8F))));
   public static final DeferredItem<Item> COMMAND_BLOCK_AXE = ITEMS.register("command_block_axe", () -> new net.minecraft.world.item.AxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK, 5.0F, -3.0F))));
   public static final DeferredItem<Item> COMMAND_BLOCK_SHOVEL = ITEMS.register("command_block_shovel", () -> new net.minecraft.world.item.ShovelItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK, 1.5F, -3.4F))));
   public static final DeferredItem<Item> COMMAND_BLOCK_HOE = ITEMS.register("command_block_hoe", () -> new net.minecraft.world.item.HoeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.COMMAND_BLOCK, -4.0F, 0.0F))));
   public static final DeferredItem<Item> WOOD_COMMAND_BLOCK_SWORD = ITEMS.register("wooden_command_block_sword", () -> new net.minecraft.world.item.SwordItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.SwordItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD, 3, -2.4F))));
   public static final DeferredItem<Item> WOOD_COMMAND_BLOCK_PICKAXE = ITEMS.register("wooden_command_block_pickaxe", () -> new net.minecraft.world.item.PickaxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD, 1.0F, -2.8F))));
   public static final DeferredItem<Item> WOOD_COMMAND_BLOCK_AXE = ITEMS.register("wooden_command_block_axe", () -> new net.minecraft.world.item.AxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD, 6.0F, -3.2F))));
   public static final DeferredItem<Item> WOOD_COMMAND_BLOCK_SHOVEL = ITEMS.register("wooden_command_block_shovel", () -> new net.minecraft.world.item.ShovelItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD, 1.5F, -3.0F))));
   public static final DeferredItem<Item> WOOD_COMMAND_BLOCK_HOE = ITEMS.register("wooden_command_block_hoe", () -> new net.minecraft.world.item.HoeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.WOOD_CMD, -4.0F, 3.0F))));
   public static final DeferredItem<Item> STONE_COMMAND_BLOCK_SWORD = ITEMS.register("stone_command_block_sword", () -> new net.minecraft.world.item.SwordItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.SwordItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD, 3, -2.4F))));
   public static final DeferredItem<Item> STONE_COMMAND_BLOCK_PICKAXE = ITEMS.register("stone_command_block_pickaxe", () -> new net.minecraft.world.item.PickaxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD, 1.0F, -2.8F))));
   public static final DeferredItem<Item> STONE_COMMAND_BLOCK_AXE = ITEMS.register("stone_command_block_axe", () -> new net.minecraft.world.item.AxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD, 6.0F, -3.2F))));
   public static final DeferredItem<Item> STONE_COMMAND_BLOCK_SHOVEL = ITEMS.register("stone_command_block_shovel", () -> new net.minecraft.world.item.ShovelItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD, 1.5F, -2.0F))));
   public static final DeferredItem<Item> STONE_COMMAND_BLOCK_HOE = ITEMS.register("stone_command_block_hoe", () -> new net.minecraft.world.item.HoeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.STONE_CMD, -3.0F, -3.0F))));
   public static final DeferredItem<Item> IRON_COMMAND_BLOCK_SWORD = ITEMS.register("iron_command_block_sword", () -> new net.minecraft.world.item.SwordItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.SwordItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD, 4, -2.8F))));
   public static final DeferredItem<Item> IRON_COMMAND_BLOCK_PICKAXE = ITEMS.register("iron_command_block_pickaxe", () -> new net.minecraft.world.item.PickaxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD, 3.0F, -3.2F))));
   public static final DeferredItem<Item> IRON_COMMAND_BLOCK_AXE = ITEMS.register("iron_command_block_axe", () -> new net.minecraft.world.item.AxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD, 6.0F, -3.1F))));
   public static final DeferredItem<Item> IRON_COMMAND_BLOCK_SHOVEL = ITEMS.register("iron_command_block_shovel", () -> new net.minecraft.world.item.ShovelItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD, 2.5F, -3.0F))));
   public static final DeferredItem<Item> IRON_COMMAND_BLOCK_HOE = ITEMS.register("iron_command_block_hoe", () -> new net.minecraft.world.item.HoeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.IRON_CMD, 9.0F, -3.5F))));
   public static final DeferredItem<Item> GOLD_COMMAND_BLOCK_SWORD = ITEMS.register("gold_command_block_sword", () -> new net.minecraft.world.item.SwordItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.SwordItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD, -1, -1.2F))));
   public static final DeferredItem<Item> GOLD_COMMAND_BLOCK_PICKAXE = ITEMS.register("gold_command_block_pickaxe", () -> new net.minecraft.world.item.PickaxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD, 1.0F, -2.8F))));
   public static final DeferredItem<Item> GOLD_COMMAND_BLOCK_AXE = ITEMS.register("gold_command_block_axe", () -> new net.minecraft.world.item.AxeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD, 6.0F, -3.0F))));
   public static final DeferredItem<Item> GOLD_COMMAND_BLOCK_SHOVEL = ITEMS.register("gold_command_block_shovel", () -> new net.minecraft.world.item.ShovelItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD, 1.5F, -3.0F))));
   public static final DeferredItem<Item> GOLD_COMMAND_BLOCK_HOE = ITEMS.register("gold_command_block_hoe", () -> new net.minecraft.world.item.HoeItem(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD,
      nonamecrackers2.witherstormmod.common.item.CommandToolTier.properties(new Item.Properties().fireResistant().rarity(Rarity.EPIC))
         .attributes(net.minecraft.world.item.DiggerItem.createAttributes(nonamecrackers2.witherstormmod.common.item.CommandToolTier.GOLD_CMD, 0.0F, -3.0F))));

   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "witherstormmod");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
      .title(Component.literal("Wither Storm (port)"))
      .icon(() -> WITHERED_BONE.get().getDefaultInstance())
      .displayItems((params, output) -> ITEMS.getEntries().forEach(e -> output.accept(e.get())))
      .build());
}
