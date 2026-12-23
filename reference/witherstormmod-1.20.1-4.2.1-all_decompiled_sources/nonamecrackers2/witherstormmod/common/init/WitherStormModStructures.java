/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.world.gen.feature.structure.BowelsStructure;
import nonamecrackers2.witherstormmod.common.world.gen.feature.structure.StormSpawnPlatformStructure;

public class WitherStormModStructures {
    public static final StructurePieceType PLATFORM = WitherStormModStructures.setTemplatePieceId(StormSpawnPlatformStructure.Piece::new);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_FEATURES = (DeferredRegister<StructureType<?>>)(DeferredRegister)DeferredRegister.create(Registries.f_256938_, "witherstormmod");
    public static final RegistryObject<StructureType<StormSpawnPlatformStructure>> STORM_SPAWN_PLATFORM = STRUCTURE_FEATURES.register("storm_spawn_platform", WitherStormModStructures::lambda$static$1);
    public static final RegistryObject<StructureType<BowelsStructure>> BOWELS = STRUCTURE_FEATURES.register("bowels", WitherStormModStructures::lambda$static$3);

    private static StructurePieceType setTemplatePieceId(StructurePieceType.StructureTemplateType type) {
        return type;
    }

    public static void registerPieceTypes() {
        Registry.m_122965_(BuiltInRegistries.f_257014_, new ResourceLocation("witherstormmod", "platform"), PLATFORM);
    }
}
