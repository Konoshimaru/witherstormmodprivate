package nonamecrackers2.witherstormmod.compat.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import nonamecrackers2.witherstormmod.common.CommandToolAnvilEvents;
import nonamecrackers2.witherstormmod.common.init.WitherStormModItems;

@JeiPlugin
public final class WitherStormModJeiPlugin implements IModPlugin {
   @Override public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath("witherstormmod", "jei"); }
   @Override public void registerRecipes(IRecipeRegistration registration) {
      ItemStack book = new ItemStack(WitherStormModItems.COMMAND_BLOCK_BOOK.get());
      List<IJeiAnvilRecipe> recipes = new ArrayList<>();
      for (var item : BuiltInRegistries.ITEM) {
         CommandToolAnvilEvents.result(item).ifPresent(result -> recipes.add(registration.getVanillaRecipeFactory()
            .createAnvilRecipe(new ItemStack(item), List.of(book), List.of(new ItemStack(result)))));
      }
      registration.addRecipes(RecipeTypes.ANVIL, recipes);
   }
}
