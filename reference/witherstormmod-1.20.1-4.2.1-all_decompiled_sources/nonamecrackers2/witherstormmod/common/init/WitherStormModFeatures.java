/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.init;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import nonamecrackers2.witherstormmod.common.world.gen.feature.BowelsPodiumFeature;
import nonamecrackers2.witherstormmod.common.world.gen.feature.CommandBlockPodiumFeature;

public class WitherStormModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = (DeferredRegister<Feature<?>>)(DeferredRegister)DeferredRegister.create(ForgeRegistries.FEATURES, "witherstormmod");
    public static final RegistryObject<CommandBlockPodiumFeature> COMMAND_BLOCK_PODIUM_FEATURE = FEATURES.register("command_block_podium", WitherStormModFeatures::lambda$static$0);
    public static final RegistryObject<BowelsPodiumFeature> BOWELS_PODIUM_FEATURE = FEATURES.register("bowels_podium", WitherStormModFeatures::lambda$static$1);

    public static Holder<ConfiguredFeature<?, ?>> getConfiguredFeature(ServerLevel level, ResourceLocation id) {
        return (Holder<ConfiguredFeature<?, ?>>)(Holder)level.m_9598_().m_175515_(Registries.f_256911_).m_246971_(ResourceKey.m_135785_(Registries.f_256911_, id));
    }
}
