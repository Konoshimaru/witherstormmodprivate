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
                output.accept(WitherStormModShapeBlocks.TAINTED_STONE_STAIRS_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_STONE_SLAB_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_COBBLESTONE_STAIRS_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_COBBLESTONE_SLAB_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_COBBLESTONE_WALL_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SANDSTONE_SLAB_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SANDSTONE_STAIRS_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SANDSTONE_WALL_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_CUT_SANDSTONE_SLAB_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SMOOTH_SANDSTONE_SLAB_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SMOOTH_SANDSTONE_STAIRS_ITEM.get());
                output.accept(WitherStormModShapeBlocks.TAINTED_SMOOTH_SANDSTONE_WALL_ITEM.get());
                output.accept(WitherStormModWoodBlocks.STRIPPED_TAINTED_LOG_ITEM.get());
                output.accept(WitherStormModWoodBlocks.STRIPPED_TAINTED_WOOD_ITEM.get());
                output.accept(WitherStormModWoodBlocks.TAINTED_WOOD_ITEM.get());
                output.accept(WitherStormModPumpkinBlocks.TAINTED_PUMPKIN_ITEM.get());
                output.accept(WitherStormModPumpkinBlocks.TAINTED_CARVED_PUMPKIN_ITEM.get());
                output.accept(WitherStormModPumpkinBlocks.TAINTED_JACK_O_LANTERN_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.INFECTED_FLESH_BLOCK_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.HARDENED_FLESH_BLOCK_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.WITHERED_PHLEGM_BLOCK_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_FLESH_VEINS_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_BONE_PILE_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_SKELETON_WALL_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_SKULL_CEILING_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_ZOMBIE_SITTING_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_ZOMBIE_WALL_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_ZOMBIE_LYING_ITEM.get());
                output.accept(WitherStormModOrganicBlocks.TAINTED_MUSHROOM_ITEM.get());
 }).build());
 private WitherStormModCreativeTabs(){}
}