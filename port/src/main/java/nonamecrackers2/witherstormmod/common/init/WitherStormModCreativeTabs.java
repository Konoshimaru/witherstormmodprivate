package nonamecrackers2.witherstormmod.common.init;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import nonamecrackers2.witherstormmod.WitherStormMod;
public final class WitherStormModCreativeTabs {
 public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,WitherStormMod.MODID);
 public static final java.util.function.Supplier<CreativeModeTab> MAIN=TABS.register("creative_tab",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.witherstormmod")).icon(()->new ItemStack(WitherStormModBlocks.TAINTED_FLESH_BLOCK_ITEM.get())).displayItems((parameters,output)->{
 output.accept(WitherStormModBlocks.TAINTED_FLESH_BLOCK_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_STONE_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_DIRT_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_SAND_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_COBBLESTONE_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_PLANKS_ITEM.get());
 output.accept(WitherStormModBlocks.TAINTED_SANDSTONE_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_CUT_SANDSTONE_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_CHISELED_SANDSTONE_ITEM.get()); output.accept(WitherStormModBlocks.TAINTED_SMOOTH_SANDSTONE_ITEM.get());
                output.accept(WitherStormModEnvironmentalItems.TAINTED_GLASS.get());
                output.accept(WitherStormModEnvironmentalItems.TAINTED_LOG.get());
                output.accept(WitherStormModEnvironmentalItems.TAINTED_LEAVES.get());
                output.accept(WitherStormModEnvironmentalItems.TAINTED_DUST_BLOCK.get());
 }).build());
 private WitherStormModCreativeTabs(){}
}