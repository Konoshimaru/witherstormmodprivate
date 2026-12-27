/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.client.jei;

@mezz.jei.api.JeiPlugin
public class WitherStormModJEICompat
implements mezz.jei.api.IModPlugin {
    private static final net.minecraft.resources.ResourceLocation ID = new net.minecraft.resources.ResourceLocation("witherstormmod", "jei_compat");
    public static final mezz.jei.api.recipe.RecipeType<nonamecrackers2.witherstormmod.common.item.crafting.ItemCraftSuperBeaconRecipe> SUPER_BEACON_ITEM_CRAFTING = (mezz.jei.api.recipe.RecipeType<nonamecrackers2.witherstormmod.common.item.crafting.ItemCraftSuperBeaconRecipe>)(mezz.jei.api.recipe.RecipeType)mezz.jei.api.recipe.RecipeType.create("witherstormmod", "item_craft_super_beacon", nonamecrackers2.witherstormmod.common.item.crafting.ItemCraftSuperBeaconRecipe.class);
    public static final mezz.jei.api.recipe.RecipeType<nonamecrackers2.witherstormmod.common.item.crafting.ResummonSuperBeaconRecipe> SUPER_BEACON_SUMMONING = (mezz.jei.api.recipe.RecipeType<nonamecrackers2.witherstormmod.common.item.crafting.ResummonSuperBeaconRecipe>)(mezz.jei.api.recipe.RecipeType)mezz.jei.api.recipe.RecipeType.create("witherstormmod", "resummoning_super_beacon", nonamecrackers2.witherstormmod.common.item.crafting.ResummonSuperBeaconRecipe.class);

    public net.minecraft.resources.ResourceLocation getPluginUid() {
        return ID;
    }

    public void registerRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.m_91087_();
        net.minecraft.world.item.crafting.RecipeManager manager = mc.f_91073_.m_7465_();
        registration.addRecipes(SUPER_BEACON_ITEM_CRAFTING, (java.util.List)manager.m_44013_((net.minecraft.world.item.crafting.RecipeType)nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes.SUPER_BEACON_ITEM.get()));
        registration.addRecipes(SUPER_BEACON_SUMMONING, (java.util.List)manager.m_44013_((net.minecraft.world.item.crafting.RecipeType)nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes.SUPER_BEACON_RESUMMON.get()));
        net.minecraft.network.chat.Component info = net.minecraft.network.chat.Component.m_237115_("withered_beacon.info");
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks.SUPER_BEACON.get()), info);
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks.SUPER_SUPPORT_BEACON.get()), info);
        net.minecraft.network.chat.Component pumpkinInfo = net.minecraft.network.chat.Component.m_237115_("witherstormmod.jei.tainted_pumpkin_info");
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks.TAINTED_PUMPKIN.get()), pumpkinInfo);
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks.TAINTED_CARVED_PUMPKIN.get()), pumpkinInfo);
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks.TAINTED_JACK_O_LANTERN.get()), pumpkinInfo);
        java.util.List<mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe> recipes = (java.util.List<mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe>)(java.util.List)com.google.common.collect.Lists.newArrayList();
        Iterator var7 = manager.m_44013_((net.minecraft.world.item.crafting.RecipeType)nonamecrackers2.witherstormmod.common.init.WitherStormModRecipeTypes.ANVIL.get()).iterator();
        while (true) {
            if (!var7.hasNext()) break;
            nonamecrackers2.witherstormmod.common.item.crafting.AnvilRecipe recipe = (nonamecrackers2.witherstormmod.common.item.crafting.AnvilRecipe)var7.next();
            net.minecraft.world.item.ItemStack[] tmp5 = new net.minecraft.world.item.ItemStack[1];
            tmp5[0] = recipe.getOutputRaw();
            recipes.add(registration.getVanillaRecipeFactory().createAnvilRecipe(java.util.Arrays.asList(recipe.getLeft().m_43908_()), java.util.Arrays.asList(recipe.getRight().m_43908_()), com.google.common.collect.Lists.newArrayList(tmp5)));
        }
        registration.addRecipes(mezz.jei.api.constants.RecipeTypes.ANVIL, recipes);
    }

    public void registerCategories(mezz.jei.api.registration.IRecipeCategoryRegistration registration) {
        mezz.jei.api.helpers.IJeiHelpers helpers = registration.getJeiHelpers();
        mezz.jei.api.recipe.category.IRecipeCategory[] tmp0 = new mezz.jei.api.recipe.category.IRecipeCategory[1];
        tmp0[0] = new nonamecrackers2.witherstormmod.client.jei.category.SuperBeaconItemCrafting(helpers.getGuiHelper());
        registration.addRecipeCategories(tmp0);
        mezz.jei.api.recipe.category.IRecipeCategory[] tmp1 = new mezz.jei.api.recipe.category.IRecipeCategory[1];
        tmp1[0] = new nonamecrackers2.witherstormmod.client.jei.category.SuperBeaconSummoning(helpers.getGuiHelper());
        registration.addRecipeCategories(tmp1);
    }

    public void registerRecipeCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        mezz.jei.api.recipe.RecipeType[] tmp0 = new mezz.jei.api.recipe.RecipeType[1];
        tmp0[0] = SUPER_BEACON_ITEM_CRAFTING;
        registration.addRecipeCatalyst(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModItems.SUPER_BEACON.get()), tmp0);
        mezz.jei.api.recipe.RecipeType[] tmp1 = new mezz.jei.api.recipe.RecipeType[1];
        tmp1[0] = SUPER_BEACON_ITEM_CRAFTING;
        registration.addRecipeCatalyst(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModItems.SUPER_SUPPORT_BEACON.get()), tmp1);
        mezz.jei.api.recipe.RecipeType[] tmp2 = new mezz.jei.api.recipe.RecipeType[1];
        tmp2[0] = SUPER_BEACON_SUMMONING;
        registration.addRecipeCatalyst(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModItems.SUPER_BEACON.get()), tmp2);
        mezz.jei.api.recipe.RecipeType[] tmp3 = new mezz.jei.api.recipe.RecipeType[1];
        tmp3[0] = SUPER_BEACON_SUMMONING;
        registration.addRecipeCatalyst(new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)nonamecrackers2.witherstormmod.common.init.WitherStormModItems.SUPER_SUPPORT_BEACON.get()), tmp3);
    }
}
