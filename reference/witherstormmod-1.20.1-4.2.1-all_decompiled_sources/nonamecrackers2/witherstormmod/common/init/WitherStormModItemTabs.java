/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class WitherStormModItemTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = (DeferredRegister<CreativeModeTab>)(DeferredRegister)DeferredRegister.create(Registries.f_279569_, "witherstormmod");
    public static final RegistryObject<CreativeModeTab> CREATIVE_TAB = TABS.register("creative_tab", WitherStormModItemTabs::lambda$static$2);
}
