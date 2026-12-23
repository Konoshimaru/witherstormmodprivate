package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraftforge.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;

/** Non-combat crafting materials from the original mod. */
public final class WitherStormModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, WitherStormMod.MODID);

    public static final java.util.function.Supplier<Item> WITHERED_BONE =
        ITEMS.register("withered_bone", () -> new Item(new Item.Properties()));
    public static final java.util.function.Supplier<Item> WITHERED_FLESH =
        ITEMS.register("withered_flesh", () -> new Item(new Item.Properties()));

    private WitherStormModItems() {}
}
